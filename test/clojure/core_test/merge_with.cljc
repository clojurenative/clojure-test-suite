(ns clojure.core-test.merge-with
  (:require [clojure.test :as t :refer [deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists merge-with

  ;; DOCSTRING:
  ;;
  ;; clojure.core/merge-with
  ;; ([f & maps])
  ;; Returns a map that consists of the rest of the maps conj-ed onto
  ;; the first.  If a key occurs in more than one map, the mapping(s)
  ;; from the latter (left-to-right) will be combined with the mapping in
  ;; the result by calling (f val-in-result val-in-latter).

  (deftest test-merge-with
    (testing "`nil`ish behavior"
      ;; `nil` maps contribute nothing, and a lone map is the result
      (is (nil? (merge-with +)))
      (is (nil? (merge-with + nil)))
      (is (nil? (merge-with + nil nil nil)))
      (is (= {} (merge-with + {} nil)))
      (is (= {} (merge-with + nil {})))
      (is (= {:a 1} (merge-with + {:a 1})))
      (is (= {:a 1} (merge-with + {:a 1} nil {})))
      (is (= {:a 1} (merge-with + {:a 1} {} nil))))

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

    (testing "the type of the first map is preserved"
      ;; only the first map determines the result's type: a sorted-map first,
      ;; followed by ordinary maps, still yields a sorted map...
      (let [result (merge-with +
                               (sorted-map :c 3 :a 1 :b 2)
                               {:b 2 :c 3 :a 1})]
        (is (= {:a 2 :b 4 :c 6} result))
        (is (sorted? result)))
      ;; ...whereas a sorted-map among the latter maps does not
      (is (not (sorted? (merge-with + {:a 1} (sorted-map :b 2))))))

    (testing "an exception thrown by `f` propagates"
      (let [boom (fn [& _] (throw (ex-info "boom" {:reason :boom})))]
        (is (p/thrown? (merge-with boom {:a 1} {:a 2})))))

    (testing "metadata on the first map is preserved"
      (let [m (with-meta {:a 1} {:from :first})]
        (is (= {:from :first} (meta (merge-with + m))))
        (is (= {:from :first} (meta (merge-with + m {:b 2}))))
        (is (= {:from :first} (meta (merge-with + m {:a 2}))))
        ;; metadata from later maps is neither preferred nor merged in
        (is (= {:from :first}
               (meta (merge-with + m (with-meta {:b 2} {:from :later})))))
        (is (nil? (meta (merge-with + {:a 1} (with-meta {:b 2} {:from :later})))))))

    (testing "values keep their own metadata"
      ;; without a collision, a value is carried over with its metadata intact,
      ;; whether it comes from the first map or a latter one
      (let [v (with-meta [1 2] {:from :value})]
        (is (= {:from :value} (meta (:a (merge-with + {:a v} {:b 2})))))
        (is (= {:from :value} (meta (:b (merge-with + {:a 1} {:b v}))))))
      ;; on a collision the result value is exactly what `f` returns, so
      ;; metadata added by `f` is what lands in the map
      (let [v (with-meta [1] {:from :input})
            f (fn [a b] (with-meta (conj a b) {:from :f}))]
        (is (= {:from :f} (meta (:a (merge-with f {:a v} {:a 2})))))))))
