(ns clojure.core-test.object-array
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists object-array

  ;; DOCSTRING:
  ;; clojure.core/object-array
  ;; [size-or-seq]
  ;; Creates an array of objects

  (deftest test-object-array
    (testing "creates an array of the requested size"
      (are [expected size] (= expected (alength (object-array size)))
        0 0
        1 1
        3 3))

    (testing "initializes each slot to nil"
      (is (= [nil nil nil] (vec (object-array 3)))))

    (testing "copies sequence elements in order"
      (are [expected input] (= expected (vec (object-array input)))
        [] []
        [1 2 3] [1 2 3]
        [:a nil :c] '(:a nil :c)
        [1 2 3] (map inc (range 3)))
      (is (= [] (vec (object-array nil)))))

    (testing "retains element references"
      (let [value [1 2]
            result (object-array [value])]
        (is (identical? value (aget result 0)))))

    (testing "rejects a negative size"
      (is (p/thrown? (object-array -1))))))
