(ns clojure.core-test.reduced
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists reduced

  ;; DOCSTRING:
  ;; clojure.core/reduced
  ;; [x]
  ;; Wraps x in a way such that a reduce will terminate with the value x

  (deftest test-reduced
    (testing "reduce terminates with the wrapped value"
      (are [expected value]
          (= expected
             (reduce (fn [_ _] (reduced value)) ; stops on the first call
                     :initial
                     [0 1 2]))
        nil nil
        false false
        :done :done)
      ;; Both reduce arities support reduced values.
      (is (= :done
             (reduce (fn [_ _] (reduced :done)) [1 2 3]))))

    (testing "the wrapped value can be retrieved with deref/@"
      ;; see https://clojure.org/reference/transducers#_early_termination
      (are [expected value]
          (= expected (deref (reduced value)))
        nil nil
        false false
        :done :done)
      (is (= :done @(reduced :done))))

    (testing "the wrapped value's metadata is preserved"
      (let [x (with-meta [:done] {:source :reduced})
            result (reduce (fn [_ _] (reduced x)) :initial [0 1])]
        (is (= x result))
        (is (= {:source :reduced} (meta result)))))

    (testing "reduce stops calling the reducer once a reduced value is returned"
      (let [seen (atom [])
            result (reduce (fn [acc x]
                             (swap! seen conj x)
                             (if (= x 2)
                               (reduced :finished)
                               acc))
                           :start
                           [1 2 3 4])]
        (is (= :finished result))
        (is (= [1 2] @seen))))

    (testing "reduce over an unbounded sequence terminates without realizing it"
      ;; A reduced value terminates the reduction early, so `reduce` must not
      ;; realize the whole infinite sequence.
      (is (= :finished
             (reduce (fn [acc x]
                       (if (= x 2)
                         (reduced :finished)
                         acc))
                     :start
                     (range)))))))
