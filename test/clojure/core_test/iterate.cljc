(ns clojure.core-test.iterate
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists iterate

  ;; DOCSTRING:
  ;; clojure.core/iterate
  ;; [f x]
  ;; Returns a lazy (infinite!) sequence of x, (f x), (f (f x)) etc.
  ;; f must be free of side-effects

  (deftest test-iterate
    (testing "lazy infinite sequence"
      (let [xs (iterate inc 0)]
        (is (= 0 (first xs)))
        (is (= '(0 1 2 3 4) (take 5 xs))))

      ;; Each value is the result of applying f to the previous value.
      (is (= '(1 2 4 8 16) (take 5 (iterate #(* 2 %) 1))))
      (is (= '(nil nil nil) (take 3 (iterate identity nil))))

      ;; iterate can be nested while remaining lazy.
      (is (= '(-1 0 1 2)
             (take 4 (iterate inc (first (iterate inc -1)))))))

    (testing "metadata on values"
      (let [xs (iterate (fn [x]
                          (with-meta (assoc x :n (inc (:n x)))
                                     {:step (inc (:n x))}))
                        (with-meta {:n 0} {:step 0}))]
        (is (= {:step 0} (meta (first xs))))
        (is (= [{:step 0} {:step 1} {:step 2}]
               (mapv meta (take 3 xs))))))

    (testing "f is called only when later values are requested"
      (let [xs (iterate (fn [_] (throw (ex-info "expected" {}))) :start)]
        (is (= :start (first xs)))
        (is (p/thrown? (second xs)))))))
