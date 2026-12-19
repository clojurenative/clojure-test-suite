(ns clojure.core-test.get-method
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists get-method

  ;; DOCSTRING:
  ;; clojure.core/get-method
  ;; [multifn dispatch-val]
  ;; Given a multimethod and a dispatch value, returns the dispatch fn
  ;; that would apply to that value, or nil if none apply and no default

  (defmulti by-value identity)
  (defmethod by-value nil [_] :nil-method)
  (defmethod by-value :a [_] :a-method)
  (defmethod by-value "s" [_] :string-method)

  (defmulti with-default identity)
  (defmethod with-default :known [_] :known-method)
  (defmethod with-default :default [_] :default-method)

  (defmulti with-custom-default identity :default ::custom-default)
  (defmethod with-custom-default :known [_] :known-method)
  (defmethod with-custom-default ::custom-default [_] :custom-default-method)

  (defmulti empty-multi identity)
  (defmulti late-arrival identity)

  (defmulti redefined identity)
  (defmethod redefined :k [_] :original)

  (def shapes-hierarchy
    (-> (make-hierarchy)
        (derive ::square ::rect)
        (derive ::rect ::shape)
        (derive ::circle ::shape)
        (derive ::colored-shape ::shape)
        (derive ::colored-square ::square)
        (derive ::colored-square ::colored-shape)))

  (defmulti by-shape identity :hierarchy #'shapes-hierarchy)
  (defmethod by-shape ::shape [_] :shape-method)
  (defmethod by-shape ::rect [_] :rect-method)
  (defmethod by-shape ::colored-shape [_] :colored-shape-method)
  (defmethod by-shape :default [_] :default-method)

  (prefer-method by-shape ::rect ::colored-shape)

  (deftest test-get-method
    (testing "returns the method matching an exact dispatch value"
      (are [expected dispatch-val] (= expected ((get-method by-value dispatch-val) dispatch-val))
        :nil-method nil
        :a-method :a
        :string-method "s"))

    (testing "returns nil when no method matches and there is no default"
      (is (nil? (get-method by-value :unknown)))
      (is (nil? (get-method empty-multi :anything))))

    (testing "falls back to the default method when no other method matches"
      (is (= :known-method ((get-method with-default :known) :known)))
      (is (= :default-method ((get-method with-default :unknown) :unknown)))
      (is (= :default-method ((get-method with-default 42) 42)))
      (is (= :default-method ((get-method with-default nil) nil))))

    (testing "respects a custom :default dispatch value"
      (is (= :known-method ((get-method with-custom-default :known) :known)))
      (is (= :custom-default-method ((get-method with-custom-default :unknown) :unknown)))
      (is (= :custom-default-method ((get-method with-custom-default :default) :default))))

    (testing "uses the multimethod's hierarchy and preferences when selecting the method"
      (is (= :shape-method ((get-method by-shape ::shape) ::shape)))
      (is (= :shape-method ((get-method by-shape ::circle) ::circle)))
      (is (= :rect-method ((get-method by-shape ::square) ::square)))
      (is (= :rect-method ((get-method by-shape ::colored-square) ::colored-square)))
      (is (= :default-method ((get-method by-shape ::triangle) ::triangle))))

    (testing "reflects methods added or replaced after definition"
      (is (nil? (get-method late-arrival :added-later)))
      (defmethod late-arrival :added-later [_] :added)
      (is (= :added ((get-method late-arrival :added-later) :added-later)))
      (is (= :original ((get-method redefined :k) :k)))
      (defmethod redefined :k [_] :replacement)
      (is (= :replacement ((get-method redefined :k) :k))))))
