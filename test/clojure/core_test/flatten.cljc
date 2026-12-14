(ns clojure.core-test.flatten
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists flatten

  ;; DOCSTRING:
  ;; clojure.core/flatten
  ;; [x]
  ;; Takes any nested combination of sequential things (lists, vectors,
  ;; etc.) and returns their contents as a single, flat lazy sequence.
  ;; (flatten nil) returns an empty sequence.

  (deftest test-flatten
    (testing "flattens nested sequential collections in order"
      (is (= '(1 2 3 4 5)
             (flatten [1 (list 2 [3]) [] [4 (list 5)]]))))

    (testing "keeps non-sequential leaves, including nil"
      (is (= '(nil 1 nil :leaf "ab")
             (flatten [nil [1 nil] :leaf "ab"]))))

    (testing "returns an empty sequence for nil and empty nested collections"
      (is (= '() (flatten nil)))
      (is (= '() (flatten [() [] [[]]]))))

    (testing "is lazy over an infinite sequence"
      (is (= '(0 1 2 3 4)
             (take 5 (flatten (map vector (range)))))))

    (testing "preserves metadata on leaf values"
      (let [leaf (with-meta 'leaf {:marker true})
            flattened (flatten [1 [2 [leaf]] [3 4]])]
        (is (= '(1 2 leaf 3 4) flattened))
        (is (= {:marker true}
               (meta (nth flattened 2))))))))
