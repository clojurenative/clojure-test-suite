(ns clojure.core-test.array-map
  (:require [clojure.test :refer [deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists array-map

  ;; DOCSTRING:
  ;; clojure.core/array-map
  ;; []
  ;; [& keyvals]
  ;; Constructs an array-map. If any keys are equal, they are handled as
  ;; if by repeated uses of assoc.

  (deftest test-array-map
    (testing "empty map and key-value pairs"
      (is (= {} (array-map)))
      (is (= {:a 1} (array-map :a 1)))
      (is (= {"a" 1, [:b :c] "2", :d nil, nil :e}
             (array-map "a" 1 [:b :c] "2" :d nil nil :e)))
      (is (= {:a {:b {:c 1} :d 2}}
             (array-map :a (array-map :b (array-map :c 1) :d 2))))
      (is (= {0 0 1 1 2 2 3 3 4 4 5 5 6 6 7 7 8 8}
             (array-map 0 0 1 1 2 2 3 3 4 4 5 5 6 6 7 7 8 8))))

    (testing "duplicate keys use the last value"
      (is (= {:a 2} (array-map :a 1 :a 2)))
      (is (= {:a 3 :b 2} (array-map :a 1 :b 2 :a 3)))
      (is (= {[:a] 2} (array-map [:a] 1 '(:a) 2)))
      (is (= {nil 2} (array-map nil 1 nil 2))))))
