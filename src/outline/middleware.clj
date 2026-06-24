(ns outline.middleware
  (:require [clojure.tools.logging :as log]
            [reitit.ring.middleware.exception :as exception])
  (:import [java.util UUID]
           [org.slf4j MDC]))

(defn wrap-request-id
  [handler]
  (fn [request]
    (let [request-id (or (get-in request [:headers "x-request-id"])
                         (str (UUID/randomUUID)))]
      ;; Add id to SLF4J mapped diagnostic context
      (MDC/put "request-id" request-id)
      (try
        (-> (handler (assoc request :request-id request-id))
            ;; Add id to request headers
            (assoc-in [:headers "X-Request-Id"] request-id))
        (finally
          (MDC/remove "request-id"))))))

(defn wrap-request-logging
  [handler]
  (fn [request]
    (let [start    (System/nanoTime)
          response (handler request)
          ms       (/ (- (System/nanoTime) start) 1e6)]
      (log/infof "%s %s -> %s (%.1f ms)"
                 (some-> (:request-method request) name .toUpperCase)
                 (:uri request)
                 (:status response)
                 ms)
      response)))

(def exception-handlers
  (merge
    exception/default-handlers
    {;; request coercion failures -> 400
     :reitit.coercion/request-coercion
     (fn [e _request]
       (log/warn "Request coercion failed")
       {:status 400
        :body {:error "request-coercion-failed"
               :problems (-> e ex-data :humanized)}})

     ;; response coercion failures -> 500
     :reitit.coercion/response-coercion
     (fn [e _request]
       (log/error e "Response coercion failed")
       {:status 500
        :body {:error "response-coercion-failed"}})

     ;; everything else
     ::exception/default
     (fn [e _request]
       (log/error e "Unhandled exception")
       {:status 500
        :body {:error "internal-server-error"}})}))
