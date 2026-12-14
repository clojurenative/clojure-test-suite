(ns clojure.set-test.intersection
  (:require [clojure.set :as set]
            [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists clojure.set/intersection

  ;; DOCSTRING:
  ;; clojure.set/intersection
  ;; [s1]
  ;; [s1 s2]
  ;; [s1 s2 & sets]
  ;; Return a set that is the intersection of the input sets

  (deftest test-intersection
    (testing "one argument"
      (are [expected s]
          (= expected (set/intersection s))
        #{} #{}
        #{nil false} #{nil false}
        #{1 2 3} #{1 2 3}))

    (testing "two arguments"
      (are [expected s1 s2]
          (= expected (set/intersection s1 s2))
        #{} #{} #{}
        #{} #{} #{1}
        #{} #{1 2} #{3 4}
        #{1 3} #{1 2 3} #{1 3 4}
        #{nil false 2} #{nil false 1 2} #{nil false 2 3}
        #{1 2 3} #{1 2 3} #{1 2 3 4}))

    (testing "three or more arguments"
      (is (= #{}
             (set/intersection #{1 2} #{2 3} #{1 3})))
      (is (= #{2}
             (set/intersection #{1 2 3} #{2 3 4} #{2 4})))
      (is (= #{1 4}
             (set/intersection #{1 2 3 4} #{1 3 4 5} #{1 4 6} #{1 4 7})))
      (is (= #{}
             (set/intersection #{1 2 3} #{} #{1 2})))
      (is (= #{3}
             (set/intersection #{1 2 3}
                               (set/intersection #{2 3 4} #{3 5})))))

    (testing "hash-set and sorted-set inputs"
      (are [expected s1 s2]
          (= expected (set/intersection s1 s2))
        #{1 3} (hash-set 1 2 3) (hash-set 1 3 4)
        #{1 3} (sorted-set 1 2 3) (sorted-set 1 3 4)
        #{1 3} (hash-set 1 2 3) (sorted-set 1 3 4)
        #{1 3} (sorted-set 1 2 3) (hash-set 1 3 4)))

    (testing "metadata of retained elements is preserved"
      (let [item (with-meta [:retained] {:tag :retained})
            result (set/intersection #{item :other} #{item})]
        (is (= #{[:retained]} result))
        (is (= {:tag :retained} (meta (first result))))))

    (testing "elements are compared by value, not identity"
      (is (= #{[:same]}
             (set/intersection #{(with-meta [:same] {:source :first})}
                               #{(with-meta [:same] {:source :second})}))))))
