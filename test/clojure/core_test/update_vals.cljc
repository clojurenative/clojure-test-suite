(ns clojure.core-test.update-vals
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists update-vals

  ;; DOCSTRING:
  ;; clojure.core/update-vals
  ;; [m f]
  ;; m f => {k (f v) ...}
  ;; 
  ;; Given a map m and a function f of 1-argument, returns a new map where the keys of m
  ;; are mapped to result of applying f to the corresponding values of m.

  (deftest test-update-vals
    (testing "transforms values and preserves keys"
      (is (= {:a 2 :b 3 :c 4}
             (update-vals {:a 1 :b 2 :c 3} inc)))
      (is (= {:a nil :b nil}
             (update-vals {:a 1 :b 2} (constantly nil))))
      (is (= {nil 1, false 2, 0 3, "s" 4}
             (update-vals {nil 0, false 1, 0 2, "s" 3} inc)))
      (is (= {:outer {:inner 2}}
             (update-vals {:outer {:inner 1}}
                          #(update-vals % inc)))))

    (testing "the function is called once for each value"
      (let [calls (atom 0)]
        (is (= {:a 10 :b 20 :c 30}
               (update-vals {:a 1 :b 2 :c 3}
                            (fn [value]
                              (swap! calls inc)
                              (* 10 value)))))
        (is (= 3 @calls))))

    (testing "an empty or nil map has no values to transform"
      (is (= {} (update-vals {} (fn [_] (throw (ex-info "not called" {}))))))
      (is (= {} (update-vals nil (fn [_] (throw (ex-info "not called" {})))))))

    (testing "identity retains value metadata"
      (let [value (with-meta [1 2] {:source :original})
            result (update-vals {:a value} identity)]
        (is (= {:a value} result))
        (is (= {:source :original} (meta (:a result))))))

    (testing "metadata of the values produced by the function is retained"
      (let [result (update-vals {:a 1 :b 2}
                                (fn [value]
                                  (with-meta [value] {:source value})))]
        (is (= {:a [1] :b [2]} result))
        (is (= {:source 1} (meta (:a result))))
        (is (= {:source 2} (meta (:b result))))))

    (testing "exceptions from the function are propagated"
      (is (p/thrown? (update-vals {:a 1}
                                  (fn [_]
                                    (throw (ex-info "boom" {})))))))))
