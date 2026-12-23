(ns clojure.core-test.to-array
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists to-array

  ;; DOCSTRING:
  ;; clojure.core/to-array
  ;; [coll]
  ;; Returns an array of Objects containing the contents of coll, which
  ;; can be any Collection.  Maps to java.util.Collection.toArray().

  (defn- array-equals-vector?
    "True when arr is an array with the same length and elements as vector v.
    Uses alength/aget directly, so a non-array arr fails the test."
    [v arr]
    (let [n (count v)]
      (and (= n (alength arr))
           (loop [i 0]
             (cond
               (= i n) true
               (= (get v i) (aget arr i)) (recur (inc i))
               :else false)))))

  (deftest test-to-array
    (testing "returns an array containing the contents of coll in order"
      (are [expected coll] (array-equals-vector? expected (to-array coll))
        [] []
        ;; Mixed Object types are preserved, including nil and false.
        [1 "a" :b nil false] [1 "a" :b nil false]
        ;; Lists are a distinct collection type from vectors; these values are
        ;; out of sorted order to catch any reordering by to-array.
        [3 1 2] '(3 1 2)
        ;; Ranges are non-list sequential collections that to-array must realize.
        [0 1 2] (range 3)))

    (testing "nil is an empty collection"
      ;; nil is not a Collection, but is accepted as an empty collection.
      (is (array-equals-vector? [] (to-array nil))))

    (testing "the contents of unordered collections are all present"
      ;; Sets and maps are unordered, so compare as sets rather than positionally.
      ;; Maps are tested separately because their elements are map entries.
      (is (= #{1 2 3} (set (to-array #{1 2 3}))))
      (is (= #{[:a 1] [:b 2]} (set (to-array {:a 1 :b 2})))))

    (testing "a string is a collection of its characters"
      ;; Strings are not Collections, but are seqable as characters.
      (is (array-equals-vector? (vec "abc") (to-array "abc"))))

    (testing "the elements are the very values in coll"
      ;; to-array stores the element references themselves, not copies.
      (let [value [1 2]]
        (is (identical? value (aget (to-array [value]) 0)))))

    (testing "to-array can be nested"
      ;; Verifies an array produced by to-array is accepted as input.
      (is (array-equals-vector? [[1 2] [3]] (to-array (to-array [[1 2] [3]])))))

    (testing "non-collections are rejected"
      ;; A number is not a collection and cannot be converted to an array.
      (is (p/thrown? (to-array 1))))))
