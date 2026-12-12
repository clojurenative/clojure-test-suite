(ns clojure.core-test.print
  (:require [clojure.test :refer [are deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists print

  ;; DOCSTRING:
  ;; clojure.core/print
  ;; [& more]
  ;; Prints the object(s) to the output stream that is the current value
  ;; of *out*.  print and println produce output for human consumption.

  (deftest test-print
    (testing "no arguments write nothing"
      (is (= "" (with-out-str (print)))))

    (testing "a single value is written without a newline"
      (are [expected value] (= expected (with-out-str (print value)))
        "a string" "a string"
        "nil" nil
        ":a-keyword" :a-keyword
        "a-symbol" 'a-symbol
        "42" 42
        "" ""))

    (testing "multiple arguments are separated by one space"
      (are [expected args] (= expected (with-out-str (apply print args)))
        "a b c" ["a" "b" "c"]
        "1 2 3" [1 2 3]
        "a nil b" ["a" nil "b"]
        ":a b 1" [:a 'b 1]
        "a  b" ["a" "" "b"]))

    (testing "strings, characters, and nested values are human-readable"
      (is (= "a b" (with-out-str (print "a b"))))
      (is (= "λ→ü" (with-out-str (print "λ→ü"))))
      (is (= (str "say " (char 34) "hi" (char 34))
             (with-out-str (print (str "say " (char 34) "hi" (char 34))))))
      (is (= (str "a" (char 10) "b")
             (with-out-str (print (str "a" (char 10) "b")))))
      (is (= "A" (with-out-str (print (char 65)))))
      (is (= " " (with-out-str (print (char 32)))))
      (is (= "[a b]" (with-out-str (print ["a" "b"]))))
      (is (= "{:a b}" (with-out-str (print {:a "b"}))))
      (is (= "abc"
             (binding [*print-readably* true]
               (with-out-str (print "abc"))))))

    (testing "successive calls append output in order without adding separators"
      (is (= "xy" (with-out-str (print "x") (print "y")))))))
