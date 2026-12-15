(ns clojure.core-test.sorted-map
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists sorted-map

  ;; DOCSTRING:
  ;; clojure.core/sorted-map
  ;; [& keyvals]
  ;; keyval => key val
  ;; Returns a new sorted map with supplied mappings.  If any keys are
  ;; equal, they are handled as if by repeated uses of assoc.

  (deftest test-sorted-map
    (testing "no keyvals"
      (is (= {} (sorted-map))))

    (testing "supplied mappings"
      (are [expected keyvals] (= expected (apply sorted-map keyvals))
        {1 :one}                 [1 :one]
        {1 :one 2 :two}          [1 :one 2 :two]
        {1 :one 2 :two 3 :three} [3 :three 1 :one 2 :two]
        {"a" 1 "b" 2}            ["b" 2 "a" 1]
        {\a 1 \b 2}              [\b 2 \a 1]
        {nil :nil 1 :one}        [1 :one nil :nil]))

    (testing "iteration is in key order"
      (let [m (sorted-map 3 :three 1 :one 2 :two)]
        (is (= [[1 :one] [2 :two] [3 :three]] (seq m)))
        (is (= [1 2 3] (keys m)))
        (is (= [:one :two :three] (vals m)))))

    (testing "equal keys are handled as if by repeated uses of assoc"
      (are [expected keyvals] (= expected (apply sorted-map keyvals))
        {1 :b}           [1 :a 1 :b]
        {1 :c}           [1 :a 1 :b 1 :c]
        {1 :one 2 :last} [2 :first 1 :one 2 :last]))

    (testing "a sorted map as a value"
      (is (= {1 {1 :a 2 :b}} (sorted-map 1 (sorted-map 2 :b 1 :a)))))))
