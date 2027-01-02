(ns clojure.core-test.split-at
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists split-at

  ;; DOCSTRING:
  ;; clojure.core/split-at
  ;; [n coll]
  ;; Returns a vector of [(take n coll) (drop n coll)]

  (deftest test-split-at
    ; Copied many of the tests from take and drop
    (testing "basics"
      (let [xs (split-at 5 (range 0 10))
            lhs (first xs)
            rhs (second xs)]
        (is (= (count xs) 2))
        (is (vector? xs))
        ;; Basic lazy behavior for take portion
        (is (p/lazy-seq? lhs))
        (is (not (realized? lhs)))
        (is (= '(0 1 2 3 4) lhs))

        ;; Basic behavior for drop portion
        (is (= '(5 6 7 8 9) rhs)))

      (is (= ['() (range 0 10)] (split-at 0 (range 10))))  ; zero
      (is (= ['(0) (range 1 10)] (split-at 1 (range 10)))) ; 1
      (is (= [(range 0 5) (range 5 10)] (split-at 5 (range 10)))) ; 5

      ;; take equal and greater than length of seq
      (is (= [(range 10) '()] (split-at 10 (range 10))))
      (is (= [(range 10) '()] (split-at 100 (range 10))))

      ;; Infinite `range` lazy seq
      (is (= (range 0 5) (first (split-at 5 (range)))))
      (is (not (realized? (second (split-at 5 (range))))))

      ;; empty seqs
      (is (= ['() '()] (split-at 5 nil)))
      (is (= ['() '()] (split-at 5 '())))
      (is (= ['() '()] (split-at 5 []))))

    (testing "exception cases"
      (is (p/thrown? (doall (first (split-at nil (range 0 10))))))
      (is (p/thrown? (doall (second (split-at nil (range 0 10)))))))))
