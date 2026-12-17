(ns clojure-application-project.rng-test
  (:refer-clojure :exclude [rand rand-int rand-nth])
  (:require [midje.sweet :refer :all]
            [clojure.data.generators :as gen]
            [clojure-application-project.rng :as rng]))

(defn- with-seed [seed f]
  (binding [gen/*rnd* (java.util.Random. seed)] (f)))

(facts "Testing rng/rand function"
       (fact "Function should return floating point number with double precision from interval [0, 1).
       With same seed value provided, every time the same sequence of random numbers should be returned."
             (let [run #(with-seed 13 (fn [] (vec (repeatedly 20 rng/rand))))]
               (= (run) (run)))
             => true)

       (fact "Function should return floating point number with double precision from interval [0, n) when n is provided.
       Checks for different intervals are below."
             (with-seed 17
                            (fn [] (every? (fn [x] (and (>= x 0.0) (< x 1.0)))
                                    (vec (repeatedly 10000 rng/rand))))) => true
             (with-seed 42
                        (fn [] (every? (fn [x] (and (>= x 0.0) (< x 5.5)))
                                       (vec (repeatedly 10000 (fn [] (rng/rand 5.5))))))) => true
                                    ;(every? (fn [x] (and (>= x 0.0) (< x 5.5)))
                                    ;        (vec (repeatedly 10000 (fn [] (gen/rand 5.5))))) => true
                                    ;(= 0.0 (gen/rand 0)) => true)))
             (with-seed 73
                        (fn [] (= 0.0 (rng/rand 0)))) => true))

(facts "Testing rng/rand-int function"
       (fact "Function should return randomly picked integer from interval between 0 and provided number n [0, n)"
             (with-seed 3 (fn [] (every? (fn [x] (<= 0 x 9)) (vec (repeatedly 10000 (fn [] (rng/rand-int 5.2)))))))
             => true

             (with-seed 7 (fn [] (= 0 (rng/rand-int 1)))) => true)

       (fact "In case of negative integer for upper bound provided, function should throw an exception"
             (with-seed 5 (fn [] (rng/rand-int 0))) => (throws IllegalArgumentException)
             (with-seed 5 (fn [] (rng/rand-int -5))) => (throws IllegalArgumentException)
             (with-seed 2 (fn [] (rng/rand-int 0))) => (throws IllegalArgumentException)))

(facts "Testing rng/rand-nth function"
       (fact "Function should always return an element contained in collection"
             (with-seed 21 #(let [c [:a :b :c :d]
                                  elc (repeatedly 1000 (fn [] (rng/rand-nth c)))]
                              (and
                                (every? (set c) elc)
                                (= (set c) (set elc))
                                (= :k (rng/rand-nth [:k]))))))
       (fact "Function should throw an exception when called on empty collection"
             (with-seed 15 (fn [] (rng/rand-nth []))) => (throws IllegalArgumentException)))