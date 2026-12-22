(ns clojure-application-project.simulation
  (:require [clojure-application-project.helpers :as helpers]
            [clojure-application-project.events :as events]
            [clojure-application-project.rng :as rng])
  (:refer-clojure :exclude [rand rand-int rand-nth]))

(def el-classico
  (helpers/make-match 1
                      (helpers/make-team "Real Madrid"
                                         [(helpers/make-player 1 "Iker Casillas" 1 "GK"
                                                               86 95 40 50 20 92 95 90 30 40 60 55 60)

                                          (helpers/make-player 2 "Dani Carvajal" 15 "RB"
                                                               83 10 82 78 65 10 10 75 78 70 75 84 75)

                                          (helpers/make-player 3 "Pepe" 3 "CB"
                                                               83 10 86 65 55 10 10 82 60 55 90 72 80)

                                          (helpers/make-player 4 "Sergio Ramos" 4 "CB"
                                                               89 10 88 70 72 10 10 85 70 65 88 78 85)

                                          (helpers/make-player 5 "Marcelo" 12 "LB"
                                                               85 10 80 84 78 10 10 80 86 72 72 84 78)

                                          (helpers/make-player 6 "Sami Khedira" 6 "CDM"
                                                               86 10 84 78 75 10 10 80 74 70 86 72 82)

                                          (helpers/make-player 7 "Luka Modric" 19 "LCM"
                                                               88 10 70 90 78 10 10 88 92 72 65 78 70)

                                          (helpers/make-player 8 "Angel Di Maria" 22 "LW"
                                                               88 10 68 86 82 10 10 82 90 78 70 90 72)
                                          (helpers/make-player 9 "Cristiano Ronaldo" 7 "ST"
                                                               92 10 55 82 94 10 10 88 92 93 85 92 80)

                                          (helpers/make-player 10 "Karim Benzema" 9 "ST"
                                                               87 10 45 78 88 10 10 85 88 90 82 82 78)

                                          (helpers/make-player 11 "Gareth Bale" 11 "RW"
                                                               91 10 60 82 90 10 10 84 88 90 80 94 82)])

                      (helpers/make-team "Barcelona"
                                         [(helpers/make-player 12 "Victor Valdes" 1 "GK"
                                                               87 94 40 55 20 90 92 88 30 40 60 55 60)
                                          (helpers/make-player 13 "Dani Alves" 22 "RB"
                                                               85 10 80 82 75 10 10 78 84 72 70 88 72)

                                          (helpers/make-player 14 "Gerard Pique" 3 "CB"
                                                               87 10 88 75 70 10 10 85 72 68 88 65 85)

                                          (helpers/make-player 15 "Javier Mascherano" 14 "CB"
                                                               85 10 86 78 70 10 10 84 74 65 85 72 82)

                                          (helpers/make-player 16 "Jordi Alba" 18 "LB"
                                                               83 10 78 80 70 10 10 75 82 65 68 90 70)
                                          (helpers/make-player 17 "Sergio Busquets" 16 "CDM"
                                                               87 10 85 88 72 10 10 88 86 68 82 60 85)

                                          (helpers/make-player 18 "Xavi" 6 "RCM"
                                                               90 10 68 94 78 10 10 90 94 72 65 65 70)

                                          (helpers/make-player 19 "Andres Iniesta" 8 "LCM"
                                                               91 10 70 92 84 10 10 88 96 78 60 82 65)
                                          (helpers/make-player 20 "Lionel Messi" 10 "ST"
                                                               94 10 55 88 95 10 10 90 96 96 70 92 75)

                                          (helpers/make-player 21 "Pedro" 7 "RW"
                                                               85 10 55 80 84 10 10 82 86 85 70 88 70)

                                          (helpers/make-player 22 "Neymar" 11 "LW"
                                                               87 10 50 84 88 10 10 84 94 86 60 90 65)])))

(def period-limits
  {1 2700,
   2 5400})

(defn last-play-from-events
  [events]
  (first (remove #(= (:event %) :card) (rseq events))))

(defn play-finished?
  [possession event-log]
  (let [event-team (:team event-log)
        event (:event event-log)
        outcome (:outcome event-log)]
    (case event
      :pass (contains? #{:bad :offside :out} outcome)
      :shot (case outcome
              (:miss :goal :saved-catch) true
              :saved-corner false
              :blocked (not= possession event-team))
      :duel (contains? #{:foul :lost} outcome)
      :cross false
      true)))

(defn half-or-match-over?
  [time half events possession]
  (and (>= time (period-limits half))
       (play-finished? possession (last-play-from-events events))))

(defn start-second-half
  [state]
  (-> state
      (assoc :ball-holder (helpers/new-ball-holder-resume-game state :away :attack))
      (assoc :half 2 :time 2700 :zone :midfield :phase :resume :possession :away)))
      ;(assoc :time 2700)
      ;(assoc :zone :midfield)
      ;(assoc :phase :resume-game)
      ;(assoc :possession :away))

(defn simulate-event
  [state]
  (let [zone (:zone state)
        duration (events/exp-rand zone)
        event (events/choose-event (:phase state))
        return-map (event state)
        event-duration (:event-duration return-map)
        new-state (:new-state return-map)]
    (if (nil? new-state)
      (println "new state je nil")
      (do
        ;(println (last (:events new-state)))
        ;(println (str "Ball holder: " (:name (:ball-holder state))))
        ;(println (str "Possession: " (:possession state)))
        ;(println (str "Time: " (:time state)))
        ;(println (str "Zone: " (:zone state)))
        ;(println (str "Phase: " (:phase state)))
        ;(println (str "Event that occured: " event))
        ;(println (str "New Ball holder: " (:name (:ball-holder new-state))))
        ;(println (str "New Possession: " (:possession new-state)))
        ;(println (str "New Time: " (+ (:time state) duration event-duration)))
        ;(println (str "New Zone: " (:zone new-state)))
        ;(println (str "New Phase: " (:phase new-state)))
        ;(println "")
        ;(if (= (:phase state) :penalty) (println "Penalty occured!"))
        ;(println (str "Shots: " (helpers/count-event new-state :away :shots)))
        ;(println (str "Shots on goal: " (helpers/count-event new-state :away :shots-on-goal)))
        ;(println (str "Saves: " (helpers/count-event new-state :home :saves)))
        ;(println (str "Goals: " (helpers/count-event new-state :away :goals)))
        (update new-state :time + duration event-duration)))))

(defn simulate-match
  [state on-event]
  (loop [curr-state state]
    (let [{:keys [time half events possession]} curr-state]
      (if (half-or-match-over? time half events possession)
        (if (= half 1)
          (let [base       (start-second-half curr-state)
                next-state (simulate-event base)]
            (on-event (subvec (:events next-state) (count (:events base))))
            (recur next-state))
          ;curr-state
          ;nil
          )
        (let [next-state (simulate-event curr-state)]
          (on-event (subvec (:events next-state) (count events)))
          (recur next-state))))))

(defn start-simulation
  [match-id home-team away-team seed on-event]
  (try
    (let [match (helpers/make-match match-id
                                    (helpers/make-team (:name home-team)
                                                       (mapv helpers/make-player-2 (:players home-team)))
                                    (helpers/make-team (:name away-team)
                                                       (mapv helpers/make-player-2 (:players away-team))))]
    (rng/with-seed seed (simulate-match match (partial on-event match-id))))
    (catch Exception e
      (println "KORISCENI SEED KOD GRESKE: " seed)
      (throw e))))

;(defn simulate-match-seed
;  [seed state]
;  (try
;    (rng/with-seed seed (simulate-match state))
;    (catch Exception e
;      (println "KORISCENI SEED KOD GRESKE: " seed)
;      (throw e))))
;
;(defn simulate-n-times
;  [n]
;  (doseq [i (range n)]
;    (let [seed (.nextLong (java.security.SecureRandom.))]
;      (println (str i " - seed: " seed))
;      (simulate-match-seed seed el-classico))))