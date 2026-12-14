(ns clojure.core-test.cat
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists cat

  ;; DOCSTRING:
  ;; clojure.core/cat
  ;; [rf]
  ;; A transducer which concatenates the contents of each input, which must be a
  ;; collection, into the reduction.

  (deftest test-cat
    (testing "concatenates the contents of each input collection"
      (is (= [1 2 3 4 5]
             (into [] cat [[1 2] '(3) [] [4 5]])))
      (is (= [] (into [] cat [])))
      ;; Only one level is concatenated; nested collections are emitted as items.
      (is (= [1 [2 3] 4]
             (into [] cat [[1 [2 3]] [4]])))
      (are [expected input] (= expected (into [] cat input))
        [] [[] '() []]
        [\a \b \c] ["ab" "" "c"]
        [[:a 1]] [{:a 1}]))

    (testing "is a transducer"
      ;; (cat rf) returns a reducing function that follows the rf protocol:
      ;; 0-arity init, 1-arity completion, 2-arity step.
      (let [rf (fn
                 ([] [])
                 ([acc] (conj acc :done))
                 ([acc x] (conj acc x)))
            xf (cat rf)]
        (is (= [] (xf)))
        (is (= [1 2 3] (xf [] [1 2 3])))
        (is (= [1 2 3] (xf (xf [] [1 2]) '(3))))
        (is (= [1 2 :done] (xf [1 2])))
        ;; the step arity reduces over the members of each input collection
        (is (= [1 2 3 4] (reduce xf (xf) [[1 2] [3 4]]))))
      ;; composes with other transducers and works with transducer consumers
      (is (= [2 3 4] (into [] (comp cat (map inc)) [[1 2] [3]])))
      (is (= [1 2 3 4] (transduce cat conj [[1 2] [3 4]])))
      (is (= [1 2 3] (sequence cat [[1] [] [2 3]]))))

    (testing "stops early on infinite inputs"
      (is (= [0 1 2]
             (into [] (comp cat (take 3)) [(range)])))
      (is (= [1 2 1 2]
             (into [] (comp cat (take 4)) (repeat [1 2]))))
      (is (= [1 2 3]
             (into [] (comp cat (take 3)) [[1 2 3 4 5] [6]]))))

    (testing "emits collection members unchanged, metadata included"
      (let [item (with-meta [:value] {:tag true})
            result (into [] cat [[item]])]
        (is (identical? item (first result)))
        (is (= {:tag true} (meta (first result))))))

    (testing "conveys reduced values from the nested reduce"
      ;; The step function reduces over the members of each input collection. If that
      ;; reducing function returns a reduced value, cat must return a reduced value too,
      ;; so that the outer reduction also stops.
      (let [rf (fn
                 ([] [])
                 ([acc] acc)
                 ([acc x] (if (= x 2)
                            (reduced (conj acc x))
                            (conj acc x))))
            xf (cat rf)
            result (xf [] [1 2 3])]
        (is (reduced? result))
        (is (= [1 2] @result))
        ;; the reduction stops instead of continuing into later input collections
        (is (= [1 2] (reduce xf [] [[1 2 3] [4 5]])))))

    (testing "non-collection input"
      (is (p/thrown? (into [] cat [1]))))))
