(ns user
  "Dev REPL entry point:
     (go)        ; start the system
     (reset)     ; reload changed namespaces and restart
     (halt)      ; stop the system
     system      ; the running system map"
  (:require [integrant.repl :refer [go reset halt]]
            [integrant.repl.state :refer [system]]
            [outline.config :as config]
            [outline.system]))

(integrant.repl/set-prep! #(config/read-config :dev))

(comment
  system
  (go)
  (reset)
  (halt)
  )
