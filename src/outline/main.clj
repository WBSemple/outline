(ns outline.main
  (:gen-class)
  (:require [clojure.tools.logging :as log]
            [integrant.core :as ig]
            [outline.config :as config]
            [outline.system]))

(defn -main [& _args]
  (let [system (ig/init (config/read-config))]
    ;; graceful shutdown on SIGTERM / Ctrl-C
    (.addShutdownHook
      (Runtime/getRuntime)
      (Thread. ^Runnable
               (fn []
                 (log/info "Shutdown signal received, halting system...")
                 (ig/halt! system))))
    (log/info "System started")
    ;; keep the main thread alive
    @(promise)))
