(ns clojure.core-test.re-seq
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists re-seq

  ;; DOCSTRING:
  ;; clojure.core/re-seq
  ;; [re s]
  ;; Returns a lazy sequence of successive matches of pattern in string,
  ;; using java.util.regex.Matcher.find(), each such match processed with
  ;; re-groups.

  (deftest test-re-seq
    (testing "successive matches"
      (are [expected re s] (= expected (vec (re-seq re s)))
        ["bbb" "bb"] #"b+"   "abbbcbba"
        ["aba"]      #"aba"  "ababa"
        []           #"z"    "abc"
        []           #"b"    ""))

    (testing "returns a lazy sequence"
      (let [matches (re-seq #"b+" "abbbcbba")]
        (is (seq? matches))
        ;; Matches after the first are computed lazily.
        (is (p/lazy-seq? (rest matches)))))

    (testing "capturing groups"
      ;; Matches with capturing groups include the whole match followed
      ;; by each captured group.
      (is (= [["abc" "b" "c"] ["abc" "b" "c"]]
             (vec (re-seq #"a(b)(c)" "xxabcyyabc")))))

    (testing "exception cases"
      (is (p/thrown? (vec (re-seq #"a" nil))))
      (is (p/thrown? (vec (re-seq #"a" 42)))))))
