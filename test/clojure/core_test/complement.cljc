(ns clojure.core-test.complement
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists complement

  ;; DOCSTRING:
  ;; clojure.core/complement
  ;; [f]
  ;; Takes a fn f and returns a fn that takes the same arguments as f,
  ;; has the same effects, if any, and returns the opposite truth value.

  (deftest test-complement
    (testing "returns the opposite truth value"
      (are [expected value]
        (= expected ((complement identity) value))
        true nil
        true false
        false 0
        false true
        false ""
        false "truthy"
        false []))

    (testing "returns a function"
      (is (fn? (complement identity))))

    (testing "calls f with the same arguments and preserves its effects"
      (let [calls (atom [])
            f (complement
                (fn
                  ([]
                   (swap! calls conj [])
                   nil)
                  ([x]
                   (swap! calls conj [x])
                   (= x :one))
                  ([x y]
                   (swap! calls conj [x y])
                   (= [x y] [1 :two]))))]
        (is (true? (f)))
        (is (false? (f :one)))
        (is (false? (f 1 :two)))
        (is (true? (f :other 3)))
        (is (= [[] [:one] [1 :two] [:other 3]] @calls))))

    (testing "propagates exceptions from the wrapped function"
      (let [thrower (complement (fn [_] (throw (ex-info "failure" {}))))]
        (is (p/thrown? (thrower :value)))))))
