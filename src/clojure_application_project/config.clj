(ns clojure-application-project.config)

(def default-client-config
  {:transport :sync
   :url "http://localhost:8082/events"
   :connect-timeout-ms 2000
   :request-timeout-ms 5000
   :http-version :http-1.1
   :retries 0
   :retry-backoff-ms 0
   :batch-size 1
   :event-delay-ms 0})

(def default-server-config
  {:port 8081
   :jetty {:min-threads 8
           :max-threads 50
           :idle-timeout-ms 60000
           :connection-idle-timeout-ms 200000
           :queue-limit 200}
   :sim {:pool-size 4
         :queue-limit 100}})

(def default-jdk-props
  {"jdk.httpclient.keepalive.timeout" "30"
   "jdk.httpclient.connectionPoolSize" "0"
   "jdk.httpclient.enableAllMethodRetry" "false"
   "jdk.httpclient.HttpClient.log" "errors"})

(defn- env [k] (System/getenv k))

(defn- parse-long* [s] (Long/parseLong (.trim ^String s)))

(defn- overrides
  [spec]
  (reduce (fn [acc [var path parse]]
            (if-let [v (env var)]
              (assoc-in acc (if (vector? path) path [path]) (parse v))
              acc))
          {} spec))

(defn- deep-merge [& ms]
  (apply merge-with (fn [a b] (if (and (map? a) (map? b)) (deep-merge a b) b)) ms))

(def ^:private client-spec
  [["TRANSPORT" :transport keyword]
   ["DISPLAY_URL" :url identity]
   ["CONNECT_TIMEOUT_MS" :connect-timeout-ms parse-long*]
   ["REQUEST_TIMEOUT_MS" :request-timeout-ms parse-long*]
   ["HTTP_VERSION" :http-version keyword]
   ["RETRIES" :retries parse-long*]
   ["RETRY_BACKOFF_MS" :retry-backoff-ms parse-long*]
   ["BATCH_SIZE" :batch-size parse-long*]
   ["EVENT_DELAY_MS" :event-delay-ms parse-long*]])

(def ^:private server-spec
  [["PORT" [:port] parse-long*]
   ["JETTY_MIN_THREADS" [:jetty :min-threads] parse-long*]
   ["JETTY_MAX_THREADS" [:jetty :max-threads] parse-long*]
   ["JETTY_IDLE_MS" [:jetty :idle-timeout-ms] parse-long*]
   ["JETTY_CONN_IDLE_MS" [:jetty :connection-idle-timeout-ms] parse-long*]
   ["JETTY_QUEUE_LIMIT" [:jetty :queue-limit] parse-long*]
   ["SIM_POOL_SIZE" [:sim :pool-size] parse-long*]
   ["SIM_QUEUE_LIMIT" [:sim :queue-limit] parse-long*]])

(def ^:private jdk-spec
  [["HTTP_KEEPALIVE_S" "jdk.httpclient.keepalive.timeout" identity]
   ["HTTP_POOL_SIZE" "jdk.httpclient.connectionPoolSize" identity]
   ["HTTP_RETRY_ALL" "jdk.httpclient.enableAllMethodRetry" identity]
   ["HTTP_LOG" "jdk.httpclient.HttpClient.log" identity]])

(defn client-config [] (merge default-client-config (overrides client-spec)))

(defn server-config [] (deep-merge default-server-config (overrides server-spec)))

(defn jdk-props [] (merge default-jdk-props (overrides jdk-spec)))

(defn apply-jdk-props!
  [props]
  (doseq [[k v] props]
    (System/setProperty k v)))

(defn validate!
  [{:keys [client server]}]
  (when-not (#{:sync :eda} (:transport client))
    (throw (ex-info "Unknown transport" {:transport (:transport client)})))
  (when-not (pos? (:batch-size client))
    (throw (ex-info "Batch size must be >= 0" {:batch-size (:batch-size client)})))
  (when-not (pos? (:pool-size (:sim server)))
    (throw (ex-info "pool-size must be > 0" {:pool-size (:sim server)})))
  (let [{:keys [min-threads max-threads]} (get-in server [:jetty])]
    (when-not (<= 1 min-threads max-threads)
      (throw (ex-info "Jetty: need 1 <= min-threads <= max-threads" {:min min-threads :max max-threads}))))
  true)

(defn jvm-snapshot []
  (let [rt (java.lang.management.ManagementFactory/getRuntimeMXBean)]
    {:java-version (System/getProperty "java.version")
     :java-vendor (System/getProperty "java.vendor")
     :java-home (System/getProperty "java.home")
     :jvm-args (vec (.getInputArguments rt))
     :max-heap-mb (quot (.maxMemory (Runtime/getRuntime)) 1048576)
     :gc (mapv #(.getName ^java.lang.management.GarbageCollectorMXBean %)
               (java.lang.management.ManagementFactory/getGarbageCollectorMXBeans))
     :cpus (.availableProcessors (Runtime/getRuntime))}))

(defn snapshot
  []
  (let [cfg {:client (client-config)
             :server (server-config)
             :jdk (jdk-props)}]
    (validate! cfg)
    (assoc cfg :env {:cpus (.availableProcessors (Runtime/getRuntime))
                     :max-heap-mb (quot (.maxMemory (Runtime/getRuntime)) 1048576)})
    (assoc cfg :jvm (jvm-snapshot))))

;Terminal command example (with almost all parameters set to custom value):
; $env:JAVA_CMD="C:\Program Files\Java\jdk-26.0.1\bin\java.exe"; $env:TRANSPORT="sync"; $env:CONNECT_TIMEOUT_MS="3000"; $env:REQUEST_TIMEOUT_MS="6000"; $env:HTTP_VERSION="http-2"; $env:RETRIES="3"; $env:RETRY_BACKOFF_MS="7"; $env:BATCH_SIZE="10"; $env:EVENT_DELAY_MS="5"; $env:JETTY_MIN_THREADS="17"; $env:JETTY_MAX_THREADS="53"; $env:JETTY_IDLE_MS="70000"; $env:JETTY_CONN_IDLE_MS="240000"; $env:JETTY_QUEUE_LIMIT="215"; $env:SIM_POOL_SIZE="13"; $env:SIM_QUEUE_LIMIT="117"; $env:HTTP_KEEPALIVE_S="36"; $env:HTTP_POOL_SIZE="2"; $env:HTTP_RETRY_ALL="true"; $env:HTTP_LOG="none"; lein run

