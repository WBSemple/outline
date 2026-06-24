(ns outline.handler
  (:require [muuntaja.core :as m]
            [outline.middleware :as mw]
            [outline.routes.health :as health]
            [reitit.coercion.malli :as malli-coercion]
            [reitit.openapi :as openapi]
            [reitit.ring :as ring]
            [reitit.ring.coercion :as coercion]
            [reitit.ring.middleware.exception :as exception]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [reitit.ring.middleware.parameters :as parameters]
            [reitit.swagger-ui :as swagger-ui]))

(defn router
  "reitit ring router"
  [opts]
  (ring/router
    [["/openapi.json"
      {:get {:no-doc true
             :openapi {:info {:title "Outline API"
                              :version "0.1.0"}}
             :handler (openapi/create-openapi-handler)}}]

     (health/routes opts)]

    {:data {:coercion malli-coercion/coercion
            :muuntaja m/instance
            :middleware [openapi/openapi-feature
                         parameters/parameters-middleware
                         muuntaja/format-negotiate-middleware
                         muuntaja/format-response-middleware
                         ;; turns exceptions into formatted error responses
                         (exception/create-exception-middleware mw/exception-handlers)
                         muuntaja/format-request-middleware
                         coercion/coerce-response-middleware
                         coercion/coerce-request-middleware]}}))

(defn app
  "ring handler"
  [opts]
  (-> (ring/ring-handler
        (router opts)
        (ring/routes
          (swagger-ui/create-swagger-ui-handler {:path ""
                                                 :url "/openapi.json"})
          (ring/create-default-handler)))
      ;; Plain Ring middleware to catch unmatched routes
      mw/wrap-request-logging
      ;; Outermost to set id first
      mw/wrap-request-id))
