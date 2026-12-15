(ns clojure.core-test.every-pred
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists every-pred

  ;; DOCSTRING:
  ;; clojure.core/every-pred
  ;; [p]
  ;; [p1 p2]
  ;; [p1 p2 p3]
  ;; [p1 p2 p3 & ps]
  ;; Takes a set of predicates and returns a function f that returns true if all of its
  ;; composing predicates return a logical true value against all of its arguments, else it returns
  ;; false. Note that f is short-circuiting in that it will stop execution on the first
  ;; argument that triggers a logical false result against the original predicates.

  (deftest test-every-pred
    (testing "takes a set of predicates and returns a function"
      (is (ifn? (every-pred number?)))
      (is (ifn? (every-pred number? pos? even? #(< % 20)))))

    ;; All four documented arities are exercised: [p], [p1 p2], [p1 p2 p3]
    ;; and [p1 p2 p3 & ps]. The returned function is called with one,
    ;; two, three and four arguments so that its variadic arity is exercised
    ;; too. Since the expected value is the literal `true` or `false`, these
    ;; assertions also check that f returns a boolean rather than merely a
    ;; truthy or falsey value.
    (testing "is true only if every predicate holds of every argument"
      (let [p1 (every-pred number?)
            p2 (every-pred number? pos?)
            p3 (every-pred number? pos? even?)
            p5 (every-pred number? pos? even? #(< % 20) #(not= 0 (mod % 3)))]
        (are [expected f args] (= expected (apply f args))
          true  p1 [1 2 3]
          false p1 [1 :not-a-number]
          true  p2 [1 2 3 4]
          false p2 [1 -2]
          false p2 [1 :not-a-number]
          true  p3 [2 4 8]
          false p3 [2 3 4]
          false p3 [2 -4]
          true  p5 [2 4 8 16]
          false p5 [2 4 22]
          false p5 [2 4 6])))

    ;; no argument is left for a predicate to reject
    (testing "is true when given no arguments"
      (are [f] (true? (f))
        (every-pred number?)
        (every-pred number? pos? even?)
        (every-pred number? pos? even? #(< % 20))))

    (testing "a predicate may return any logical true value"
      (is (true? ((every-pred (constantly 0)) :arg)))
      (is (true? ((every-pred (constantly :truthy)) :arg)))
      (is (false? ((every-pred (constantly nil)) :arg)))
      (is (false? ((every-pred (constantly false)) :arg))))

    (testing "a predicate may be any ifn"
      (is (true? ((every-pred #{1 2 3}) 1 2)))
      (is (false? ((every-pred #{1 2 3}) 1 4))))

    (testing "stops at the first argument that triggers a logical false result"
      (let [seen (atom [])
            f (every-pred (fn [x]
                            (swap! seen conj x)
                            (not= :stop x)))]
        (is (false? (f :first :stop :never-seen)))
        (is (= [:first :stop] @seen))))

    (testing "an exception thrown by a predicate propagates"
      (is (p/thrown? ((every-pred (fn [_] (throw (ex-info "Boom!" {})))) 1)))
      (is (p/thrown? ((every-pred number? (fn [_] (throw (ex-info "Boom!" {})))) 1))))

    (testing "the returned function is itself a predicate"
      (let [f (every-pred (every-pred number? pos? even?) #(< % 20))]
        (is (true? (f 2 4 8)))
        (is (false? (f 2 4 22)))))))
