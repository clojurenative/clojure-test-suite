(ns clojure.set-test.union
  (:require [clojure.set :as set]
            [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists set/union

  ;; DOCSTRING:
  ;; clojure.set/union
  ;; []
  ;; [s1]
  ;; [s1 s2]
  ;; [s1 s2 & sets]
  ;; Return a set that is the union of the input sets

  (deftest test-union
    (testing "zero arguments"
      (is (= #{} (set/union))))

    (testing "one set"
      (is (= #{} (set/union #{})))
      (is (= #{:a :b} (set/union #{:a :b}))))

    (testing "two sets"
      (is (= #{:a :b :c}
             (set/union #{:a :b} #{:b :c})))
      (is (= #{nil false :a :b}
             (set/union #{nil false :a} #{false nil :b}))))

    (testing "hash-set and sorted-set inputs"
      (are [expected s1 s2]
          (= expected (set/union s1 s2))
        #{1 2 3} (hash-set 1 2) (hash-set 2 3)
        #{1 2 3} (sorted-set 1 2) (sorted-set 2 3)
        #{1 2 3} (hash-set 1 2) (sorted-set 2 3)
        #{1 2 3} (sorted-set 1 2) (hash-set 2 3)))

    (testing "three or more sets"
      (is (= #{:a :b :c :d}
             (set/union #{:a :b} #{} #{:b :c} #{:a :d})))
      (is (= #{1 2 3 4}
             (set/union (sorted-set 1 2) (hash-set 2 3) (sorted-set 4))))
      (is (= #{1 2 3 4}
             (set/union (hash-set 1 2) (sorted-set 2 3) (hash-set 4)))))

    (testing "colliding equal elements"
      (let [a (with-meta [:x] {:id :a})
            b (with-meta [:x] {:id :b})
            c (with-meta [:x] {:id :c})
            d (with-meta [:x] {:id :d})
            kept-id (fn [s]
                      (-> (first (filter #(= [:x] %) s))
                          meta
                          :id))]
        (testing "two sets of equal size keep the element from the first set"
          (are [expected s1 s2]
              (= expected (kept-id (set/union s1 s2)))
            :a #{a} #{b}
            :b #{b} #{a}))

        (testing "two sets keep the element from the larger set"
          (are [expected s1 s2]
              (= expected (kept-id (set/union s1 s2)))
            :a #{a :pad1} #{b}
            :b #{a} #{b :pad1}))

        (testing "three or more equal-sized sets containing the colliding element keep it from the last set"
          (are [expected sets]
              (= expected (kept-id (apply set/union sets)))
            :c [#{a} #{b} #{c}]
            :b [#{a} #{c} #{b}]
            :d [#{a} #{b} #{c} #{d}]))

        (testing "three or more sets keep the element from the last largest set when it contains the colliding element"
          (are [expected s1 s2 s3]
              (= expected (kept-id (set/union s1 s2 s3)))
            :a #{a :pad1 :pad2} #{b} #{c}
            :b #{a} #{b :pad1 :pad2} #{c}
            :c #{a} #{b} #{c :pad1 :pad2}
            :b #{a :pad1} #{b :pad1} #{c}
            :c #{a :pad1} #{b} #{c :pad1}))

        (testing "when the last largest set lacks the colliding element, the first remaining set containing it keeps it"
          (are [expected s1 s2 s3]
              (= expected (kept-id (set/union s1 s2 s3)))
            :a #{a} #{b} #{:pad1 :pad2}
            :b #{:pad1 :pad2} #{b} #{a}
            :a #{a} #{:pad1 :pad2} #{b}
            :b #{b} #{:pad1 :pad2} #{a}
            :a #{a :pad1} #{:pad1 :pad2} #{c}))))))
