(ns clojure.core-test.cond-minus-gt-gt
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists cond->>

  ;; DOCSTRING:
  ;; clojure.core/cond->>
  ;; [expr & clauses]
  ;; Takes an expression and a set of test/form pairs. Threads expr (via ->>)
  ;; through each form for which the corresponding test expression
  ;; is true.  Note that, unlike cond branching, cond->> threading does not short circuit
  ;; after the first true test expression.

  (deftest test-cond->>
    (testing "with no clauses, expr is returned unchanged"
      (is (= 42 (cond->> 42)))
      (is (nil? (cond->> nil)))
      (is (= [1 2] (cond->> [1 2])))
      (is (= {:a 1} (cond->> {:a 1})))
      (is (= "abc" (cond->> "abc"))))

    (testing "expr is threaded through every form whose test is true"
      (is (= 2 (cond->> 1
                 true inc)))
      (is (= 2 (cond->> 1
                 (odd? 1) (+ 1))))
      (is (= [1 2 3] (cond->> [3]
                       true (into [1 2]))))
      (is (= {:a 1 :b 2} (cond->> {:b 2}
                           true (merge {:a 1})))))

    (testing "forms whose test is false or nil are skipped"
      (is (= 1 (cond->> 1
                 false inc)))
      (is (= 1 (cond->> 1
                 nil inc)))
      (is (= 1 (cond->> 1
                 (even? 1) inc)))
      (is (= [1 2] (cond->> [1 2]
                     false (conj 3)
                     nil (conj 4)))))

    (testing "clauses use `->>` semantics: expr is inserted as the last item"
      (is (= 8 (cond->> 2
                 true (- 10))))
      (is (= "bca" (cond->> "a"
                     true (str "b" "c"))))
      (is (= :one (cond->> 1
                    true (get {1 :one}))))
      (is (= [1 2 3] (cond->> 3
                       true (vector 1 2))))
      (is (= [1 3 4 2] (cond->> 2
                         true (conj [1] 3 4)))))
    ;; NOTE: single-argument forms such as `(inc x)`, `{1 :one}` and `#{1 2}`
    ;; cannot distinguish `->` from `->>`, so every form above takes the
    ;; threaded value in a position that pins it as the LAST argument.

    (testing "any value other than false or nil selects its form"
      (is (= 2 (cond->> 1
                 :a inc)))
      (is (= 2 (cond->> 1
                 0 inc)))
      (is (= 2 (cond->> 1
                 "" inc)))
      (is (= 2 (cond->> 1
                 [] inc))))

    (testing "selected forms are threaded in order and do not short circuit"
      (is (= 9 (cond->> 1
                 true (+ 2)
                 true (* 3))))
      (is (= 5 (cond->> 1
                 true (* 3)
                 true (+ 2))))
      (is (= 3 (cond->> 1
                 true inc
                 false inc
                 true inc)))
      (is (= '(:b :a) (cond->> '()
                        true (cons :a)
                        true (cons :b)
                        nil (cons :ignored)
                        true identity))))

    (testing "every test is evaluated exactly once, in order"
      (let [tests (atom [])]
        (is (= 3 (cond->> 1
                   (do (swap! tests conj :first) true) inc
                   (do (swap! tests conj :second) false) inc
                   (do (swap! tests conj :third) true) inc)))
        (is (= [:first :second :third] @tests))))

    (testing "the form of a false test is never evaluated"
      (let [forms (atom [])]
        (is (= 1 (cond->> 1
                   false ((fn [x] (swap! forms conj :first) x))
                   true identity
                   nil ((fn [x] (swap! forms conj :second) x)))))
        (is (= [] @forms))))

    (testing "expr is evaluated exactly once, however many tests are true"
      (let [evals (atom 0)]
        (is (= 3 (cond->> (do (swap! evals inc) 1)
                   true inc
                   true inc)))
        (is (= 1 @evals)))
      (let [evals (atom 0)]
        (is (= 1 (cond->> (do (swap! evals inc) 1)
                   false inc
                   nil inc)))
        (is (= 1 @evals))))

    (testing "cond->> works with lazy and infinite sequences"
      (is (= 1 (cond->> (map inc (range))
                 true first)))
      (is (= [0 1 2] (cond->> (range)
                       true (take 3))))
      (is (= [1 2 3] (cond->> (range)
                       true (take 3)
                       true (map inc))))
      (is (= [0 1 2] (cond->> (range)
                       false (take 1)
                       true (take 3)))))

    (testing "metadata on the threaded value is preserved when the form preserves it"
      (let [m (with-meta [1 2] {:a 1})]
        (is (= {:a 1} (meta (cond->> m
                              true identity))))
        (is (= {:a 1} (meta (cond->> m
                              false identity))))))

    (testing "a nil expr is threaded like any other value"
      (is (nil? (cond->> nil
                  false inc)))
      (is (nil? (cond->> nil
                  nil inc)))
      (is (true? (cond->> nil
                   true nil?)))
      (is (= '(:a nil) (cond->> nil
                         true (list :a)))))

    (testing "cond->> composes with ->> and with itself"
      (is (= 3 (cond->> (->> 1
                             inc)
                 true inc)))
      (is (= 6 (->> (cond->> 1
                      true inc) (* 3))))
      (is (= 3 (cond->> (cond->> 1
                          true inc)
                 true inc)))
      (is (= [4 3 2] (->> (cond->> [1 2 3]
                            true (map inc))
                          reverse))))))
