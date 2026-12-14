(ns clojure.core-test.condp
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists condp

  ;; DOCSTRING:
  ;; clojure.core/condp
  ;; [pred expr & clauses]
  ;; Takes a binary predicate, an expression, and a set of clauses.
  ;; Each clause can take the form of either:
  ;;
  ;; test-expr result-expr
  ;;
  ;; test-expr :>> result-fn
  ;;
  ;; Note :>> is an ordinary keyword.
  ;;
  ;; For each clause, (pred test-expr expr) is evaluated. If it returns
  ;; logical true, the clause is a match. If a binary clause matches, the
  ;; result-expr is returned, if a ternary clause matches, its result-fn,
  ;; which must be a unary function, is called with the result of the
  ;; predicate as its argument, the result of that call being the return
  ;; value of condp. A single default expression can follow the clauses,
  ;; and its value will be returned if no clause matches. If no default
  ;; expression is provided and no clause matches, an
  ;; IllegalArgumentException is thrown.

  (deftest test-condp
    (testing "predicate arguments and clause order"
      ;; The predicate arg order is test-expr followed by expr
      (is (= :less (condp < 5
                     3 :less
                     7 :greater
                     :default)))
      (is (= :first (condp = :x
                      :x :first
                      :x :second
                      :default)))
      (is (= :default (condp = :x
                        :y :not-matched
                        :default))))

    (testing "only false and nil predicate results fail to match"
      (is (= :matched
             (condp (fn [test _] test) :expr
               false :false
               nil :nil
               "truthy" :matched
               :default)))
      (is (= :matched
             (condp (fn [test _] test) :expr
               0 :matched
               :default))))

    (testing "binary clauses and defaults return their values"
      (is (false? (condp = :x
                    :x false
                    :default)))
      (is (nil? (condp = :x
                  :x nil
                  :default)))
      ;; :>> is a keyword except when it marks a ternary clause.
      (is (= :matched (condp = :>>
                        :>> :matched)))
      (is (= :>> (condp = :x
                   :other :not-matched
                   :>>)))
      (is (= :matched (condp = :x
                        :x :matched
                        (throw (ex-info "unreachable" {}))))))

    (testing "the :>> function receives the predicate result"
      (is (= 42
             (condp (fn [test expr] (get expr test)) {:answer 41}
               :answer :>> inc
               :default)))
      (is (p/thrown? (condp = :x
                       :x :>> (fn [_] (throw (ex-info "result failure" {})))))))

    (testing "clauses are evaluated in order and stop at the first match"
      (let [log (volatile! [])]
        (is (= :second
               (condp (fn [test expr]
                        (vswap! log conj [:predicate test expr])
                        (= test expr))
                   (do (vswap! log conj :expr) :b)
                 (do (vswap! log conj :test-1) :a)
                 (do (vswap! log conj :result-1) :first)
                 (do (vswap! log conj :test-2) :b)
                 (do (vswap! log conj :result-2) :second)
                 (do (vswap! log conj :test-3) :c)
                 (do (vswap! log conj :result-3) :third)
                 (do (vswap! log conj :default) :default))))
        (is (= [:expr
                :test-1 [:predicate :a :b]
                :test-2 [:predicate :b :b]
                :result-2]
               @log))))

    (testing "no matching clause without a default throws"
      (is (p/thrown? (condp = 1 2 :two))))))
