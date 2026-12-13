(ns clojure.core-test.transduce
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists transduce

  ;; DOCSTRING:
  ;; clojure.core/transduce
  ;; [xform f coll]
  ;; [xform f init coll]
  ;; reduce with a transformation of f (xf). If init is not
  ;; supplied, (f) will be called to produce it. f should be a reducing
  ;; step function that accepts both 1 and 2 arguments, if it accepts
  ;; only 2 you can add the arity-1 with 'completing'. Returns the result
  ;; of applying (the transformed) xf to init and the first item in coll,
  ;; then applying xf to that result and the 2nd item, etc. If coll
  ;; contains no items, returns init and f is not called. Note that
  ;; certain transforms may inject or skip items.

  (deftest test-transduce
    (testing "transduce uses a reducer-provided or explicit init, passes transformed inputs, and completes the reduction"
      (let [calls (atom [])
            rf (fn
                 ([] (swap! calls conj :init) 10)
                 ([result] (swap! calls conj [:complete result]) result)
                 ([result input]
                  (swap! calls conj [:step result input])
                  (+ result input)))]
        (is (= 15 (transduce (map inc) rf [1 2])))
        (is (= 15 (transduce (map inc) + 10 [1 2])))
        (is (= [:init
                [:step 10 2]
                [:step 12 3]
                [:complete 15]]
               @calls))))

    (testing "an empty collection returns the explicit init without invoking the reducing step function"
      (let [steps (atom [])
            rf (fn
                 ([result] result)
                 ([result input]
                  (swap! steps conj input)
                  (conj result input)))]
        (is (= [:init] (transduce identity rf [:init] [])))
        (is (= [] @steps))))

    (testing "transducers can skip inputs and emit multiple outputs"
      (is (= [1 1 3 3]
             (transduce (comp (filter odd?) (mapcat #(repeat 2 %)))
                        conj [] [1 2 3]))))

    (testing "a terminating transducer can consume an infinite source"
      (is (= [1 2 3]
             (transduce (comp (map inc) (take 3)) conj [] (range)))))))
