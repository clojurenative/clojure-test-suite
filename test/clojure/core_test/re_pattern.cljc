(ns clojure.core-test.re-pattern
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists re-pattern

  ;; DOCSTRING:
  ;; clojure.core/re-pattern
  ;; [s]
  ;; Returns an instance of java.util.regex.Pattern, for use, e.g. in
  ;; re-matcher.

  (deftest test-re-pattern
    (testing "returns a pattern object, not the source string"
      ;; The concrete class is implementation-specific, so we only check
      ;; that the string itself is not handed back.
      (is (not (string? (re-pattern "a(b+)c")))))

    (testing "the string is interpreted as regex syntax, not literal text"
      (are [expected s text] (= expected (re-find (re-pattern s) text))
        ["abbbc" "bbb"] "a(b+)c" "xxabbbcyy"
        "abc"           "a.c"    "abc"
        "a.c"           "a\\.c"  "a.c"
        nil             "a\\.c"  "abc"
        "ab"            "^ab$"   "ab"
        ;; The empty string is a valid regex that matches the empty string.
        ""              ""       "abc"))

    (testing "a single pattern can be used against many strings"
      (let [pattern (re-pattern "a(b+)c")]
        (is (= ["abbbc" "bbb"] (re-find pattern "xxabbbcyy")))
        (is (= ["abc" "b"] (re-find pattern "abc")))
        ;; A failed search does not disturb the compiled pattern.
        (is (nil? (re-find pattern "ac")))
        (is (= ["abbbc" "bbb"] (re-find pattern "xxabbbcyy")))))

    (testing "use with re-matcher"
      ;; The docstring calls out re-matcher by name as a consumer of the
      ;; returned pattern. ClojureScript does not provide re-matcher.
      #?(:cljs nil
         :default
         (let [matcher (re-matcher (re-pattern "a(b+)") "xxabbbcyy")]
           (is (= ["abbb" "bbb"] (re-find matcher))))))

    (testing "exceptions"
      ;; The argument must be a string containing a valid regex.
      (are [x] (p/thrown? (re-pattern x))
        nil
        42
        "a("))))
