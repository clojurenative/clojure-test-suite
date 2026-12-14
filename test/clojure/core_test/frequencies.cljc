(ns clojure.core-test.frequencies
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists frequencies

  ;; DOCSTRING:
  ;; clojure.core/frequencies
  ;; [coll]
  ;; Returns a map from distinct items in coll to the number of times
  ;; they appear.

  (deftest test-frequencies
    (testing "returns a map"
      (is (map? (frequencies [:a]))))

    (testing "counts each distinct item"
      (are [expected coll] (= expected (frequencies coll))
        {} []                           ; empty collection
        {} nil                          ; nil is an empty collection
        {:a 1} [:a]
        {:a 3 :b 2} [:a :b :a :b :a]
        {:a 2 :b 1} (list :a :b :a))) ; works on seqs, not just vectors

    (testing "items are distinct by =, not by identity"
      (let [k1 (vector :k)
            k2 (vector :k)]
        ;; make sure the keys are equal but not the same object
        (is (not (identical? k1 k2)))
        (is (= {k1 2} (frequencies [k1 k2])))))

    (testing "counts nil and false as items"
      (is (= {nil 2 false 2 true 1}
             (frequencies [nil false nil true false]))))))
