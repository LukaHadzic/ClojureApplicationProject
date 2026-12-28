(ns clojure-application-project.codec
  (:require [muuntaja.core :as m]
            [camel-snake-kebab.core :as csk]))

;mapper - map camelCase, kebab-case and keywords into strings, builds everything into JSON response
(def muuntaja-instance
  (m/create
    (-> m/default-options
        (assoc-in [:formats "application/json" :decoder-opts]
                  {:decode-key-fn csk/->kebab-case-keyword})
        (assoc-in [:formats "application/json" :encoder-opts]
                  {:encode-key-fn csk/->camelCaseString}))))