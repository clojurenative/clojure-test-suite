(ns clojure.core-test.list-star
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists list*

  ;; DOCSTRING:
  ;; clojure.core/list*
  ;; [args]
  ;; [a args]
  ;; [a b args]
  ;; [a b c args]
  ;; [a b c d & more]
  ;; Creates a new seq containing the items prepended to the rest, the
  ;; last of which will be treated as a sequence.

  (deftest test-list*
    (testing "the single argument is treated as a sequence"
      (is (= '(1 2 3) (list* [1 2 3])))
      (is (seq? (list* [1 2 3])))
      ;; the elements of the sequence are not flattened
      (is (= '([1 2] [3 4]) (list* [[1 2] [3 4]])))
      ;; any seqable is treated as a sequence, not just vectors
      (is (= '(:a \b \c) (list* :a "bc")))
      (is (empty? (list* [])))
      (is (empty? (list* nil))))

    (testing "arguments are prepended to the final sequence"
      (are [expected form] (= expected form)
        '(:a 1 2)                (list* :a [1 2])
        '(:a :b 1 2)             (list* :a :b [1 2])
        '(:a :b :c 1 2)          (list* :a :b :c [1 2])
        '(:a :b :c :d 1 2)       (list* :a :b :c :d [1 2])
        ;; [a b c d & more]: any number of additional arguments
        '(:a :b :c :d :e 1 2)    (list* :a :b :c :d :e [1 2])
        '(:a :b :c :d :e :f 1 2) (list* :a :b :c :d :e :f [1 2])
        ;; prepended arguments are not spliced
        '([1 2] 3 4)             (list* [1 2] '(3 4))
        ;; nil is a value just like any other when it is prepended
        '(nil 1 2)               (list* nil [1 2])))

    (testing "an empty final sequence contributes nothing"
      (are [expected form] (= expected form)
        '(:a)    (list* :a [])
        '(:a)    (list* :a '())
        '(:a)    (list* :a nil)
        '(:a :b) (list* :a :b nil)))

    (testing "an infinite final sequence is not realized"
      (is (= '(:a 0 1 2) (take 4 (list* :a (range))))))

    (testing "nesting"
      (is (= '(1 2 3 4) (list* 1 (list* 2 (list* 3 [4])))))
      (is (= '(1 2 3 4) (list* 1 2 (list* 3 [4])))))

    (testing "a non-seqable final argument throws"
      (is (p/thrown? (list* 42)))
      (is (p/thrown? (list* :a 42)))
      (is (p/thrown? (list* :a :b 42))))))
