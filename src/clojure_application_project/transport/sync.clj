(ns clojure-application-project.transport.sync
  (:require [hato.client :as hc]
            [muuntaja.core :as m]
            [clojure-application-project.codec :refer [muuntaja-instance]]))

(defonce latencies (atom []))

(defn reset-metrics! [] (reset! latencies []))

(defn- make-http-client
  [{:keys [connect-timeout-ms http-version]}]
  (hc/build-http-client {:connect-timeout connect-timeout-ms
                         :version http-version}))

(defn- encode [payload] (slurp (m/encode muuntaja-instance "application/json" payload)))

(defn make-sync-sender
  [{:keys [url request-timeout-ms retries retry-backoff-ms] :as cfg}]
  (let [client (make-http-client cfg)]
    (fn send! [match-id events]
      (let [t0 (System/nanoTime)
            body (encode {:match-id match-id
                          :events (if (sequential? events) events [events])})]
        (loop [attempt 0]
          (let [resp (try (hc/post url
                                   {:http-client client
                                    :headers {"Content-Type" "application/json"}
                                    :body body
                                    :timeout request-timeout-ms
                                    :throw-exceptions? false})
                          (catch Exception e {:status -1 :error e}))]
            (cond
              (<= 200 (:status resp) 299)
              (do (swap! latencies conj (- (System/nanoTime) t0))
                resp)

              (< attempt retries)
              (do (when (pos? retry-backoff-ms) (Thread/sleep retry-backoff-ms))
                  (recur (inc attempt)))

              :else
              (throw (ex-info "Java microservice rejected an event"
                              {:status (:status resp)
                               :attempts (inc attempt)
                               :match-id match-id
                               :cause (:error resp)})))))))))

(defn make-on-event
  [send! match-id {:keys [batch-size event-delay-ms]}]
  (let [buf (atom [])
        flush! (fn []
                (let [out @buf]
                  (when (seq out)
                    (reset! buf [])
                    (send! match-id out))))]
    {:on-event (fn [events]
                 (swap! buf into events)
                 (when (>= (count @buf) batch-size) (flush!))
                 (when (pos? event-delay-ms) (Thread/sleep event-delay-ms)))
     :flush flush!}))