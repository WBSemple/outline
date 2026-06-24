(ns outline.system
  (:require [clojure.tools.logging :as log]
            [integrant.core :as ig]
            [org.httpkit.server :as hk]
            [outline.handler :as handler]))

(defmethod ig/init-key :app/config [_ config]
  config)

(defmethod ig/init-key :handler/root [_ opts]
  (handler/app opts))

(defmethod ig/init-key :server/http-kit [_ {:keys [handler port]}]
  (log/info "Starting HTTP server on" port)
  (hk/run-server handler {:port port
                          :legacy-return-value? false}))

(defmethod ig/halt-key! :server/http-kit [_ server]
  (log/info "Stopping HTTP server")
  @(hk/server-stop! server {:timeout 5000}))
