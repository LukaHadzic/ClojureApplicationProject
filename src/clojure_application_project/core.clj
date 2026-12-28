(ns clojure-application-project.core
  (:gen-class)
  (:require [jsonista.core :as j]
            [reitit.ring :as ring]
            [ring.adapter.jetty :refer [run-jetty]]
            [muuntaja.core :as m]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [clojure-application-project.codec :refer [muuntaja-instance]]
            [hato.client :as hc]
            [clojure-application-project.config :as config]
            [clojure-application-project.transport.sync :as sync]
            [clojure-application-project.runtime :as runtime]
            [clojure-application-project.helpers :as helpers]
            [clojure-application-project.simulation :as simulation])
  (:refer-clojure :exclude [rand rand-int rand-nth])
  (:import (java.util.concurrent ThreadPoolExecutor
                                 RejectedExecutionException)))

;(def el-classico
;  (helpers/make-match 1
;    (helpers/make-team "Real Madrid"
;                       [(helpers/make-player 1 "Iker Casillas" 1 "GK"
;                                                          86 95 40 50 20 92 95 90 30 40 60 55 60)
;
;                                     (helpers/make-player 2 "Dani Carvajal" 15 "RB"
;                                                       83 10 82 78 65 10 10 75 78 70 75 84 75)
;
;                                  (helpers/make-player 3 "Pepe" 3 "CB"
;                                                       83 10 86 65 55 10 10 82 60 55 90 72 80)
;
;                                  (helpers/make-player 4 "Sergio Ramos" 4 "CB"
;                                                       89 10 88 70 72 10 10 85 70 65 88 78 85)
;
;                                  (helpers/make-player 5 "Marcelo" 12 "LB"
;                                                       85 10 80 84 78 10 10 80 86 72 72 84 78)
;
;                                  (helpers/make-player 6 "Sami Khedira" 6 "CDM"
;                                                        86 10 84 78 75 10 10 80 74 70 86 72 82)
;
;                                   (helpers/make-player 7 "Luka Modric" 19 "LCM"
;                                                        88 10 70 90 78 10 10 88 92 72 65 78 70)
;
;                                   (helpers/make-player 8 "Angel Di Maria" 22 "LW"
;                                                        88 10 68 86 82 10 10 82 90 78 70 90 72)
;                                   (helpers/make-player 9 "Cristiano Ronaldo" 7 "ST"
;                                                      92 10 55 82 94 10 10 88 92 93 85 92 80)
;
;                                 (helpers/make-player 10 "Karim Benzema" 9 "ST"
;                                                      87 10 45 78 88 10 10 85 88 90 82 82 78)
;
;                                 (helpers/make-player 11 "Gareth Bale" 11 "RW"
;                                                      91 10 60 82 90 10 10 84 88 90 80 94 82)])
;
;    (helpers/make-team "Barcelona"
;                       [(helpers/make-player 12 "Victor Valdes" 1 "GK"
;                                                          87 94 40 55 20 90 92 88 30 40 60 55 60)
;                        (helpers/make-player 13 "Dani Alves" 22 "RB"
;                                                       85 10 80 82 75 10 10 78 84 72 70 88 72)
;
;                                  (helpers/make-player 14 "Gerard Pique" 3 "CB"
;                                                       87 10 88 75 70 10 10 85 72 68 88 65 85)
;
;                                  (helpers/make-player 15 "Javier Mascherano" 14 "CB"
;                                                       85 10 86 78 70 10 10 84 74 65 85 72 82)
;
;                                  (helpers/make-player 16 "Jordi Alba" 18 "LB"
;                                                       83 10 78 80 70 10 10 75 82 65 68 90 70)
;                        (helpers/make-player 17 "Sergio Busquets" 16 "CDM"
;                                                        87 10 85 88 72 10 10 88 86 68 82 60 85)
;
;                                   (helpers/make-player 18 "Xavi" 6 "RCM"
;                                                        90 10 68 94 78 10 10 90 94 72 65 65 70)
;
;                                   (helpers/make-player 19 "Andres Iniesta" 8 "LCM"
;                                                        91 10 70 92 84 10 10 88 96 78 60 82 65)
;                        (helpers/make-player 20 "Lionel Messi" 10 "ST"
;                                                      94 10 55 88 95 10 10 90 96 96 70 92 75)
;
;                                 (helpers/make-player 21 "Pedro" 7 "RW"
;                                                      85 10 55 80 84 10 10 82 86 85 70 88 70)
;
;                                 (helpers/make-player 22 "Neymar" 11 "LW"
;                                                      87 10 50 84 88 10 10 84 94 86 60 90 65)])))
;
;(defn simulate-event
;  [state]
;  (let [zone (:zone state)
;        duration (events/exp-rand zone)
;        event (events/choose-event (:phase state))
;        return-map (event state)
;        event-duration (:event-duration return-map)
;        new-state (:new-state return-map)]
;    (if (nil? new-state)
;      (println "new state je nil")
;      (do
;        ;(println (last (:events new-state)))
;        ;(println (str "Ball holder: " (:name (:ball-holder state))))
;        ;(println (str "Possession: " (:possession state)))
;        ;(println (str "Time: " (:time state)))
;        ;(println (str "Zone: " (:zone state)))
;        ;(println (str "Phase: " (:phase state)))
;        ;(println (str "Event that occured: " event))
;        ;(println (str "New Ball holder: " (:name (:ball-holder new-state))))
;        ;(println (str "New Possession: " (:possession new-state)))
;        ;(println (str "New Time: " (+ (:time state) duration event-duration)))
;        ;(println (str "New Zone: " (:zone new-state)))
;        ;(println (str "New Phase: " (:phase new-state)))
;        ;(println "")
;        ;(if (= (:phase state) :penalty) (println "Penalty occured!"))
;        ;(println (str "Shots: " (helpers/count-event new-state :away :shots)))
;        ;(println (str "Shots on goal: " (helpers/count-event new-state :away :shots-on-goal)))
;        ;(println (str "Saves: " (helpers/count-event new-state :home :saves)))
;        ;(println (str "Goals: " (helpers/count-event new-state :away :goals)))
;        (update new-state :time + duration event-duration)))))
;
;(defn simulate-match
;  [state]
;  (loop [curr-state state]
;    (let [time (:time curr-state)
;          ]
;      (if (>= time 5400)
;        ;(do
;        ;  (helpers/show-match-end curr-state)
;        ;  curr-state)
;        nil
;        (recur (simulate-event curr-state))))))
;
;(defn simulate-match-seed
;  [state seed]
;  (try
;    (rng/with-seed seed (simulate-match state))
;    (catch Exception e
;      (println "KORISCENI SEED KOD GRESKE: " seed)
;      (throw e))))

;;378934 - KORISCENI SEED KOD GRESKE:  278813455225398217
;;378933 - Jedan pre: 2560389430012035928
;;Mora se napraviti poluvreme
;;Greska dodje negde kod penala - izgleda u slucaju kada svi napadaci dobiju crveni karton pa nema ko da se izabere da
;; izvede penal!

(defonce sender (atom nil))
(defonce sim-pool (atom nil))
(defonce client-cfg (atom nil))
(defonce server (atom nil))
(defonce rejected (atom 0))
(defonce failed (atom 0))

;check request if all the data is present and valid
(defn validate-request
  [{:keys [match-id home-team away-team seed]}]
  (cond-> []
          (nil? match-id) (conj {:error "Missing match-id"})
          (nil? seed)     (conj {:error "Missing seed value"})
          :always         (into (helpers/validate-team "home-team" home-team))
          :always         (into (helpers/validate-team "away-team" away-team))))

(defn- run-match!
  [match-id home-team away-team seed]
  (let [{:keys [on-event flush]} (sync/make-on-event @sender match-id @client-cfg)]
    (try
      (simulation/start-simulation match-id home-team away-team seed on-event)
      (flush)
      (catch Throwable t
        (swap! failed inc)
        (println "Simulation failed: " match-id (ex-message t))))))

(defn handle-request
  [body]
  (let [errors (seq (validate-request body))]
    (if errors
      {:status 400 :body {:errors errors}}
      (let [{:keys [match-id home-team away-team seed]} body]
        (try
          (.submit ^ThreadPoolExecutor @sim-pool
                   ^Runnable #(run-match! match-id home-team away-team seed))
          {:status 202 :body {:match-id match-id}}
          (catch RejectedExecutionException _
            (swap! rejected inc)
            {:status 503 :body {:error "Simulation pool saturated"}}))))))

(def app
  (ring/ring-handler
    (ring/router
      [["/api/simulate"
        {:post {:handler (fn [{:keys [body-params]}] (handle-request body-params))}}]]
      {:data {:muuntaja muuntaja-instance
              :middleware [muuntaja/format-middleware]}})
    (ring/create-default-handler)))

(defn start!
  []
  (let [cfg (config/snapshot)]
    (config/apply-jdk-props! (:jdk cfg))
    (reset! client-cfg (:client cfg))
    (reset! sender (sync/make-sync-sender (:client cfg)))
    (reset! sim-pool (runtime/make-sim-pool (get-in cfg [:server :sim])))
    (reset! server (runtime/start-server! app (:server cfg)))
    (println "CONFIG: " (pr-str cfg))
    cfg))

(defn stop!
  []
  (when-let [s @server] (.stop s) (reset! server nil)))

(defn -main [& _]
  (start!)
  (.addShutdownHook (Runtime/getRuntime) (Thread. ^Runnable stop!))
  @(promise))
;(defn simulate-n-times
;  [n]
;  (doseq [i (range n)]
;    (let [seed (.nextLong (java.security.SecureRandom.))]
;      (println (str i " - seed: " seed))
;      (simulate-match-seed el-classico seed))))



;(def el-class-fin
;  (simulate-match el-classico))
;
;(defn -main
;  "I don't do a whole lot ... yet."
;  [& args]
;  (let [el-classico (helpers/make-match
;                      (helpers/make-team "Real Madrid"
;                                         {:goalkeeper [(helpers/make-player 1 "Iker Casillas"
;                                                                            86 95 40 50 20 92 95 90 30 40 60 55 60)]
;
;                                          :defense [(helpers/make-player 2 "Dani Carvajal"
;                                                                         83 10 82 78 65 10 10 75 78 70 75 84 75)
;
;                                                    (helpers/make-player 3 "Pepe"
;                                                                         83 10 86 65 55 10 10 82 60 55 90 72 80)
;
;                                                    (helpers/make-player 4 "Sergio Ramos"
;                                                                         89 10 88 70 72 10 10 85 70 65 88 78 85)
;
;                                                    (helpers/make-player 5 "Marcelo"
;                                                                         85 10 80 84 78 10 10 80 86 72 72 84 78)]
;
;                                          :midfield [(helpers/make-player 6 "Sami Khedira"
;                                                                          86 10 84 78 75 10 10 80 74 70 86 72 82)
;
;                                                     (helpers/make-player 7 "Luka Modric"
;                                                                          88 10 70 90 78 10 10 88 92 72 65 78 70)
;
;                                                     (helpers/make-player 8 "Angel Di Maria"
;                                                                          88 10 68 86 82 10 10 82 90 78 70 90 72)]
;
;                                          :attack [(helpers/make-player 9 "Cristiano Ronaldo"
;                                                                        92 10 55 82 94 10 10 88 92 93 85 92 80)
;
;                                                   (helpers/make-player 10 "Karim Benzema"
;                                                                        87 10 45 78 88 10 10 85 88 90 82 82 78)
;
;                                                   (helpers/make-player 11 "Gareth Bale"
;                                                                        91 10 60 82 90 10 10 84 88 90 80 94 82)]})
;
;                      (helpers/make-team "Barcelona"
;                                         {:goalkeeper [(helpers/make-player 12 "Victor Valdes"
;                                                                            87 94 40 55 20 90 92 88 30 40 60 55 60)]
;
;                                          :defense [(helpers/make-player 13 "Dani Alves"
;                                                                         85 10 80 82 75 10 10 78 84 72 70 88 72)
;
;                                                    (helpers/make-player 14 "Gerard Pique"
;                                                                         87 10 88 75 70 10 10 85 72 68 88 65 85)
;
;                                                    (helpers/make-player 15 "Javier Mascherano"
;                                                                         85 10 86 78 70 10 10 84 74 65 85 72 82)
;
;                                                    (helpers/make-player 16 "Jordi Alba"
;                                                                         83 10 78 80 70 10 10 75 82 65 68 90 70)]
;
;                                          :midfield [(helpers/make-player 17 "Sergio Busquets"
;                                                                          87 10 85 88 72 10 10 88 86 68 82 60 85)
;
;                                                     (helpers/make-player 18 "Xavi"
;                                                                          90 10 68 94 78 10 10 90 94 72 65 65 70)
;
;                                                     (helpers/make-player 19 "Andres Iniesta"
;                                                                          91 10 70 92 84 10 10 88 96 78 60 82 65)]
;
;                                          :attack [(helpers/make-player 20 "Lionel Messi"
;                                                                        94 10 55 88 95 10 10 90 96 96 70 92 75)
;
;                                                   (helpers/make-player 21 "Pedro"
;                                                                        85 10 55 80 84 10 10 82 86 85 70 88 70)
;
;                                                   (helpers/make-player 22 "Neymar"
;                                                                        87 10 50 84 88 10 10 84 94 86 60 90 65)]}))]
;
;    (simulate-match el-classico)))