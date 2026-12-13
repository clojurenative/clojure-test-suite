(ns clojure.core-test.extend-protocol
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists extend-protocol

  ;; DOCSTRING:
  ;; clojure.core/extend-protocol
  ;; [p & specs]
  ;; Useful when you want to provide several implementations of the same
  ;; protocol all at once. Takes a single protocol and the implementation
  ;; of that protocol for one or more types. Expands into calls to
  ;; extend-type:
  ;;
  ;; (extend-protocol Protocol
  ;; AType
  ;; (foo [x] ...)
  ;; (bar [x y] ...)
  ;; BType
  ;; (foo [x] ...)
  ;; (bar [x y] ...)
  ;; AClass
  ;; (foo [x] ...)
  ;; (bar [x y] ...)
  ;; nil
  ;; (foo [x] ...)
  ;; (bar [x y] ...))
  ;;
  ;; expands into:
  ;;
  ;; (do
  ;; (clojure.core/extend-type AType Protocol
  ;; (foo [x] ...)
  ;; (bar [x y] ...))
  ;; (clojure.core/extend-type BType Protocol
  ;; (foo [x] ...)
  ;; (bar [x y] ...))
  ;; (clojure.core/extend-type AClass Protocol
  ;; (foo [x] ...)
  ;; (bar [x y] ...))
  ;; (clojure.core/extend-type nil Protocol
  ;; (foo [x] ...)
  ;; (bar [x y] ...)))

  (defprotocol Tagged
    (tag [this])
    (tag-with [this detail]))

  (deftype First [])
  (deftype Second [])

  ;; A type that the declaration below does not extend.
  (deftype Unlisted [])

  ;; One declaration extends the protocol to every kind of target the
  ;; docstring names: two types, a class, and nil.
  (extend-protocol Tagged
    First
    (tag [_] :first)
    (tag-with [_ detail] [:first detail])

    Second
    (tag [_] :second)
    (tag-with [_ detail] [:second detail])

    #?(:cljr System.String :cljs string :default String)
    (tag [_] :string)
    (tag-with [_ detail] [:string detail])

    nil
    (tag [_] :nil)
    (tag-with [_ detail] [:nil detail]))

  (deftest test-extend-protocol
    (testing "one declaration implements every listed method for every listed target"
      ;; Each implementation tags its result with a value local to itself, so
      ;; the results can only differ if a different implementation ran.
      (are [expected value] (= expected (tag value))
        :first (->First)
        :second (->Second)
        :string "a string"
        :nil nil)
      (are [expected value] (= expected (tag-with value :detail))
        [:first :detail] (->First)
        [:second :detail] (->Second)
        [:string :detail] "a string"
        [:nil :detail] nil))

    (testing "a type that the declaration does not list is not extended"
      (is (p/thrown? (tag (->Unlisted)))))))
