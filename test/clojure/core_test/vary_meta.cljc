(ns clojure.core-test.vary-meta
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists vary-meta

  ;; DOCSTRING:
  ;; clojure.core/vary-meta
  ;; [obj f & args]
  ;; Returns an object of the same type and value as obj, with
  ;; (apply f (meta obj) args) as its metadata.

  (deftest test-vary-meta
    (testing "transforms metadata while preserving the object value and type"
      (let [obj (with-meta [1 2 3] {:a 1})
            result (vary-meta obj #(assoc % :b 2))]
        (is (= [1 2 3] result))
        (is (vector? result))
        (is (= {:a 1 :b 2} (meta result)))
        (is (= {:a 1} (meta obj)))))

    (testing "passes additional arguments to the metadata function"
      (let [obj (with-meta [:item] {:a 1})
            result (vary-meta obj assoc :b 2 :c 3)]
        (is (= [:item] result))
        (is (= {:a 1 :b 2 :c 3} (meta result)))))

    (testing "applies the function to nil metadata"
      (let [result (vary-meta [1] assoc :a 1)]
        (is (= [1] result))
        (is (= {:a 1} (meta result)))))

    (testing "propagates exceptions from the metadata function"
      (is (p/thrown? (vary-meta [] (fn [_] (throw (ex-info "failure" {})))))))))
