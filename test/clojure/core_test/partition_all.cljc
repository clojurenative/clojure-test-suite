(ns clojure.core-test.partition-all
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists partition-all

  ;; DOCSTRING:
  ;; clojure.core/partition-all
  ;; [n]
  ;; [n coll]
  ;; [n step coll]
  ;; Returns a lazy sequence of lists like partition, but may include
  ;; partitions with fewer than n items at the end.  Returns a stateful
  ;; transducer when no collection is provided.

  (deftest test-partition-all
    (testing "arity 2 - (partition-all n coll)"
      (let [partitions (partition-all 3 (range 7))]
        (is (p/lazy-seq? partitions))
        (is (not (realized? partitions)))
        (is (= '((0 1 2) (3 4 5) (6)) partitions)))

      (are [expected n coll]
           (= expected (partition-all n coll))
        '((0 1 2) (3 4 5)) 3 (range 6)
        '((0 1) (2 3) (4)) 2 (range 5)
        '((0 1 2)) 5 (range 3))

      (is (= '() (partition-all 3 nil)))
      (is (= '() (partition-all 3 '())))

      ;; Partitioning an infinite sequence only needs to realize the
      ;; requested partitions.
      (is (= '((0 1 2) (3 4 5) (6 7 8))
             (take 3 (partition-all 3 (range)))))

      ;; Items retain their metadata when grouped into partitions.
      (let [item (with-meta [1] {:source :input})]
        (is (= {:source :input}
               (meta (ffirst (partition-all 2 [item [2]])))))))

    (testing "arity 3 - (partition-all n step coll)"
      (are [expected n step coll]
           (= expected (partition-all n step coll))
        '((0 1 2) (3 4 5) (6)) 3 3 (range 7)
        '((0 1 2) (2 3 4) (4 5 6) (6)) 3 2 (range 7)
        '((0 1) (3 4) (6)) 2 3 (range 7))

      ;; Infinite sequence with step only realizes the requested partitions.
      (is (= '((0 1 2) (2 3 4) (4 5 6))
             (take 3 (partition-all 3 2 (range)))))

      (is (= '() (partition-all 3 2 nil)))
      (is (= '() (partition-all 3 2 '()))))

    (testing "arity 1 - transducer"
      ;; A stateful transducer can be applied to separate inputs
      ;; independently, flushing a final partial partition and not
      ;; emitting an empty partition when input divides evenly.
      (let [partitioner (partition-all 3)]
        (are [expected coll] (= expected (into [] partitioner coll))
          [[0 1 2] [3 4 5] [6]] (range 7)
          [[0 1 2] [3 4 5]] (range 6)
          [[10 11 12] [13]] (range 10 14)
          [] [])
        (is (= [[1 2 3] [4 5]]
               (into [] (comp (map inc) partitioner) (range 5))))))))
