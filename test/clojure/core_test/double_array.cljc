(ns clojure.core-test.double-array
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists double-array

  ;; DOCSTRING:
  ;; clojure.core/double-array
  ;; [size-or-seq]
  ;; [size init-val-or-seq]
  ;; Creates an array of doubles

  ;; CLJS's double-array is documented there as not coercing, and it only
  ;; treats a seq as a source of initial values: a vector is repeated as a
  ;; scalar value instead, a size is filled with nils rather than zeroes, a
  ;; short seq is padded with nils rather than zeroes, and a nil size is not
  ;; rejected. The cases that depend on those behaviours are left to the other
  ;; dialects.
  (deftest test-double-array
    (testing "one-argument arity"
      (testing "a size creates a zero-initialized array"
        #?(:cljs nil
           :default
           (is (= [0.0 0.0 0.0] (vec (double-array 3)))))
        (is (= [] (vec (double-array 0)))))
      (testing "a sequence creates an array with the same values in order"
        (is (= [0.0 1.5 -2.25] (vec (double-array [0 1.5 -2.25]))))
        (is (= [1.0 2.5 3.0] (vec (double-array '(1 2.5 3)))))
        (is (= [0.0 1.0] (vec (double-array (range 2))))))
      (testing "nil is an empty sequence"
        (is (= [] (vec (double-array nil))))))

    (testing "two-argument arity"
      (testing "a scalar init value initializes every element"
        (are [expected size init-val] (= expected (vec (double-array size init-val)))
          [2.5 2.5 2.5] 3 2.5
          [-1.5 -1.5] 2 -1.5
          [] 0 2.5)
        (are [expected size init-val] (= expected (vec (double-array size init-val)))
          [2.5 2.5 2.5] 3 (double 2.5)
          ;; an init value that is not a double is stored as one
          [4.0 4.0 4.0] 3 4
          [-1.0 -1.0] 2 -1))

      (testing "a seq init value initializes the elements in order"
        (are [expected size init-val] (= expected (vec (double-array size init-val)))
          [4.0 5.5 6.0] 3 '(4 5.5 6)
          ;; a longer seq is truncated to the size
          [1.0 2.0] 2 '(1 2 3 4)
          ;; an unbounded seq is read only as far as the size
          [0.0 1.0] 2 (range)))

      #?@(:cljs []
          :default
          [(testing "a vector init value initializes the elements in order"
             (are [expected size init-val] (= expected (vec (double-array size init-val)))
               [4.0 5.5 6.0] 3 [4 5.5 6]
               ;; a longer vector is truncated to the size
               [1.0 2.0] 2 [1 2 3 4]
               ;; a shorter vector is zero-padded to the size
               [1.0 2.0 0.0 0.0] 4 [1 2]))
           (testing "a short seq init value is zero-padded to the size"
             (are [expected size init-val] (= expected (vec (double-array size init-val)))
               [1.0 2.0 0.0 0.0] 4 '(1 2)
               [5.0 0.0 0.0] 3 '(5)))
           (testing "a nil init value leaves the array zero-initialized"
             (is (= [0.0 0.0 0.0] (vec (double-array 3 nil)))))
           (testing "a nil size throws"
             (is (p/thrown? (double-array nil [1.0 2.0]))))]))))
