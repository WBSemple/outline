(ns outline.config
  (:require [aero.core :as aero]
            [clojure.java.io :as io]
            [integrant.core :as ig]))

(defmethod aero/reader 'ig/ref
  [_ _ value]
  (ig/ref value))

(defn read-config
  ([]
   (read-config (keyword (or (System/getProperty "APP_PROFILE")
                             (System/getenv "APP_PROFILE")
                             "dev"))))
  ([profile]
   (aero/read-config (io/resource "config.edn") {:profile profile})))
