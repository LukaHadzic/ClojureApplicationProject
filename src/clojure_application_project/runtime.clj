(ns clojure-application-project.runtime
  (:require [ring.adapter.jetty :refer [run-jetty]])
  (:import (java.util.concurrent ThreadPoolExecutor TimeUnit BlockingQueue
                                 ArrayBlockingQueue SynchronousQueue
                                 RejectedExecutionHandler
                                 ThreadPoolExecutor$AbortPolicy)))

(defn make-sim-pool
  [{:keys [pool-size queue-limit]}]
  (let [^BlockingQueue queue (if (pos? queue-limit)
                               (ArrayBlockingQueue. (int queue-limit))
                               (SynchronousQueue.))
        ^RejectedExecutionHandler handler (ThreadPoolExecutor$AbortPolicy.)]
    (ThreadPoolExecutor.
      (int pool-size) (int pool-size)
      0 TimeUnit/MILLISECONDS
      queue
      handler)))

(defn start-server!
  [handler {:keys [port jetty]}]
  (run-jetty handler
             {:port port
              :join? false
              :min-threads (:min-threads jetty)
              :max-threads (:max-threads jetty)
              :thread-idle-timeout (:idle-timeout-ms jetty)
              :max-idle-time (:connection-idle-timeout-ms jetty)
              :max-queued-requests (:queue-limit jetty)}))
