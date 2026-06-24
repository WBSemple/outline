(ns outline.routes.health)

(defn routes [_opts]
  ["/health"
   {:get {:summary "Liveness healthcheck"
          :tags ["system"]
          :responses {200 {:body [:map [:status [:enum "ok"]]]}}
          :handler (fn [_request]
                     {:status 200
                      :body {:status "ok"}})}}])
