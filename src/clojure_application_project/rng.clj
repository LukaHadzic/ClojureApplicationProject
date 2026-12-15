(ns clojure-application-project.rng
  (:refer-clojure :exclude [rand rand-int rand-nth])
  (:require [clojure.data.generators :as gen]))

(defmacro with-seed [seed & body]
  `(binding [gen/*rnd* (java.util.Random. (long ~seed))]
     (doall (do ~@body))))

(defn rand
  ([]  (.nextDouble ^java.util.Random gen/*rnd*))
  ([n] (* n (.nextDouble ^java.util.Random gen/*rnd*))))

(defn rand-int
  [n]
    (.nextInt ^java.util.Random gen/*rnd* (int n)))

(defn rand-nth
  [c]
    (nth c (rand-int (count c))))
