(ns build
  "Build tasks. Run with:  clj -T:build uber"
  (:require [clojure.tools.build.api :as b]))

(def app "outline")
(def main-ns 'outline.main)
(def version "test")
(def class-dir "target/classes")
(def uber-file (format "target/%s-%s-standalone.jar" app version))

(defn- basis []
  (b/create-basis {:project "deps.edn"}))

(defn clean [_]
  (b/delete {:path "target"}))

(defn uber [_]
  (clean nil)
  (b/copy-dir {:src-dirs ["src" "resources"]
               :target-dir class-dir})
  (b/compile-clj {:basis (basis)
                  :ns-compile [main-ns]
                  :class-dir class-dir})
  (b/uber {:class-dir class-dir
           :uber-file uber-file
           :basis (basis)
           :main main-ns})
  (println "Built" uber-file))
