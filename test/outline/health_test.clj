(ns outline.health-test
  (:require [clojure.test :refer [deftest is testing]]
            [muuntaja.core :as m]
            [outline.handler :as handler]
            [ring.mock.request :as mock]))

(def app (handler/app {}))

(deftest health-endpoint
  (testing "GET /health is happy"
    (let [response (app (-> (mock/request :get "/health")
                            (mock/header "accept" "application/json")))
          body     (m/decode m/instance "application/json" (:body response))]
      (is (= 200 (:status response)))
      (is (= {:status "ok"} body)))))
