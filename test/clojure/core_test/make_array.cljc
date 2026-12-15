(ns clojure.core-test.make-array
  (:require [clojure.test :as t :refer [are deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists make-array

  ;; DOCSTRING:
  ;; clojure.core/make-array
  ;; [type len]
  ;; [type dim & more-dims]
  ;; Creates and returns an array of instances of the specified class of
  ;; the specified dimension(s).  Note that a class object is required.
  ;; Class objects can be obtained by using their imported or
  ;; fully-qualified name.  Class objects for the primitive types can be
  ;; obtained using, e.g., Integer/TYPE.

  (deftest test-make-array
    (let [object-type (type "")]
      (testing "creates a one-dimensional array of the requested length"
        (let [array (make-array object-type 3)]
          (is (= 3 (alength array)))
          (is (nil? (aget array 0)))
          (is (nil? (aget array 2))))
        (is (= 0 (alength (make-array object-type 0)))))

      (testing "the array holds instances of the specified class"
        (let [array (make-array object-type 2)]
          (aset array 0 "a string")
          (is (= "a string" (aget array 0)))
          (is (nil? (aget array 1))))
        ;; CLJS makes a plain JavaScript array, which ignores the class and
        ;; accepts any value.
        #?(:cljs nil
           :default
           (is (p/thrown? (aset (make-array object-type 1) 0 :not-a-string)))))

      (testing "a class object for a primitive type makes a primitive array"
        ;; A primitive array's slots hold the primitive's default value rather
        ;; than nil. CLJS ignores the type argument, so its slots are always
        ;; nil, as asserted above. The .NET runtime has one class per primitive
        ;; type, so the type of a cast value is the primitive type itself,
        ;; whereas on the JVM the type of a cast value is a reference class.
        #?(:cljs nil
           :cljr (is (= [0 0] (vec (make-array (type (int 1)) 2))))
           :default (is (= [0 0] (vec (make-array Integer/TYPE 2))))))

      (testing "creates nested arrays with the requested dimensions"
        (let [array (make-array object-type 2 3)]
          (is (= 2 (alength array)))
          (is (= 3 (alength (aget array 0))))
          (is (= 3 (alength (aget array 1))))
          (is (nil? (aget array 0 0)))
          (is (nil? (aget array 1 2)))
          (testing "every inner array is its own array"
            (aset array 0 0 "only in row 0")
            (is (= "only in row 0" (aget array 0 0)))
            (is (nil? (aget array 1 0)))))
        (let [array (make-array object-type 2 3 4)]
          (is (= 2 (alength array)))
          (is (= 3 (alength (aget array 0))))
          (is (= 3 (alength (aget array 1))))
          (is (= 4 (alength (aget (aget array 0) 0))))
          (is (= 4 (alength (aget array 1 2))))
          (is (nil? (aget (aget (aget array 1) 2) 3)))))

      (testing "zero-sized dimensions create empty arrays"
        (let [array (make-array object-type 2 0)]
          (is (= 2 (alength array)))
          (is (= 0 (alength (aget array 0))))
          (is (= 0 (alength (aget array 1)))))
        (is (= 0 (alength (make-array object-type 0 3)))))

      (testing "a class object is required"
        ;; CLJS ignores the type argument altogether, so it rejects none of
        ;; these.
        #?(:cljs nil
           :default
           (are [cls] (p/thrown? (make-array cls 2))
             "not a class"  ; a string
             :not-a-class   ; a keyword
             nil))))))       ; nothing at all
