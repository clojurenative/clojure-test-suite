(ns clojure.core-test.merge-with
  (:require [clojure.test :as t :refer [deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(defn second-arg [_a b] b)

;; Docstring:
;;
;; "Returns a map that consists of the rest of the maps conj-ed onto the
;; first. If a key occurs in more than one map, the mapping(s) from the
;; latter (left-to-right) will be combined with the mapping in the result
;; by calling (f val-in-result val-in-latter)."

(when-var-exists
 merge-with
 (deftest test-merge-with
   (testing "`merge-with`"

     (testing "`nil`ish behavior"
       ;; `nil` maps contribute nothing, and a lone map is the result
       (is (nil? (merge-with second-arg)))
       (is (nil? (merge-with second-arg nil)))
       (is (nil? (merge-with second-arg nil nil nil)))
       (is (= {} (merge-with second-arg {} nil)))
       (is (= {} (merge-with second-arg nil {})))
       (is (= {:a 1} (merge-with second-arg {:a 1})))
       (is (= {:a 1} (merge-with second-arg {:a 1} nil {})))
       (is (= {:a 1} (merge-with second-arg {:a 1} {} nil))))

     (testing "`f` is applied left-to-right, only for duplicate keys"
       (let [calls (atom [])
             f     (fn [a b] (swap! calls conj [a b]) (+ a b))]
         ;; `f` is never called when there is no duplicate key
         (is (= {:a 1 :b 10 :c 100} (merge-with f {:a 1 :b 10} {:c 100})))
         (is (= [] @calls))
         ;; calls are (f val-in-result val-in-latter), folded left-to-right
         (is (= {:a 7 :b 10 :c 100}
                (merge-with f {:a 1 :b 10} {:c 100 :a 2} {:a 4})))
         (is (= [[1 2] [3 4]] @calls))))

     (testing "falsey keys and values are handled like any other"
       (is (= {:a [true false]} (merge-with vector {:a true} {:a false})))
       (is (= {:a [nil 1]} (merge-with vector {:a nil} {:a 1})))
       (is (= {nil "ab", false "cd"}
              (merge-with str {nil "a", false "c"} {nil "b", false "d"}))))

     (testing "a `nil` returned by `f` is kept as the new mapping's value"
       (is (= {:a nil} (merge-with (constantly nil) {:a 1} {:a 2}))))

     (testing "duplicate mappings are combined according to `f`"
       (is (= {:a 3} (merge-with + {:a 1} {:a 2})))
       (is (= {:a 3 :b 1} (merge-with + {:a 1} {:b 1} nil {:a 2})))
       ;; a key may collide without appearing in the first map
       (is (= {:a 3 :b 1} (merge-with + {:b 1} {:a 1} {:a 2})))
       (is (= {:a [1 2] :b 3} (merge-with (fn [a b] (if (vector? a)
                                                      (conj a b)
                                                      [a b]))
                                          {:a 1} {:a 2} {:b 3}))))

     (testing "the result is the first map conjoined with the rest"
       (let [result (merge-with +
                                (sorted-map :c 3 :a 1 :b 2)
                                (sorted-map :b 2 :c 3 :a 1))]
         (is (= {:a 2 :b 4 :c 6} result))
         (is (sorted? result)))))))
