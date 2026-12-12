(ns clojure.core-test.doall
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists doall

  ;; DOCSTRING:
  ;; clojure.core/doall
  ;; [coll]
  ;; [n coll]
  ;; When lazy sequences are produced via functions that have side
  ;; effects, any effects other than those needed to produce the first
  ;; element in the seq do not occur until the seq is consumed. doall can
  ;; be used to force any effects. Walks through the successive nexts of
  ;; the seq, retains the head and returns it, thus causing the entire
  ;; seq to reside in memory at one time.

  (deftest test-doall
    (testing "realizes a lazy sequence and returns its values"
      (let [realized (atom [])
            coll (map (fn [x]
                        (swap! realized conj x)
                        x)
                      '(1 2 3))]
        (is (= [] @realized))
        (let [result (doall coll)]
          (is (= [1 2 3] @realized))
          (is (= [1 2 3] (vec result)))
          ;; Traversing the result again does not repeat the lazy effects.
          (is (= [1 2 3] @realized)))))

    (testing "the two-argument arity realizes a bounded portion"
      (letfn [(values [realized n]
                (lazy-seq
                  (swap! realized conj n)
                  (cons n (values realized (inc n)))))]
        (let [realized (atom [])
              coll (values realized 0)
              result (doall 3 coll)]
          ;; A finite bound lets doall return even though coll is infinite.
          (is (seq @realized))
          (is (= '(0 1 2) (take 3 @realized)))
          (is (= '(0 1 2 3 4) (take 5 result))))))))
