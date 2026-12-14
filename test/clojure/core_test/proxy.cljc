(ns clojure.core-test.proxy
  (:require [clojure.test :refer [deftest is testing]]
            [clojure.core-test.portability :as p #?(:cljs :refer-macros :default :refer) [when-var-exists]]))

(when-var-exists proxy

  ;; DOCSTRING:
  ;; clojure.core/proxy
  ;; [class-and-interfaces args & fs]
  ;; class-and-interfaces - a vector of class names
  ;; 
  ;; args - a (possibly empty) vector of arguments to the superclass
  ;; constructor.
  ;; 
  ;; f => (name [params*] body) or
  ;; (name ([params*] body) ([params+] body) ...)
  ;; 
  ;; Expands to code which creates a instance of a proxy class that
  ;; implements the named class/interface(s) by calling the supplied
  ;; fns. A single class, if provided, must be first. If not provided it
  ;; defaults to Object.
  ;; 
  ;; The interfaces names must be valid interface types. If a method fn
  ;; is not provided for a class method, the superclass method will be
  ;; called. If a method fn is not provided for an interface method, an
  ;; UnsupportedOperationException will be thrown should it be
  ;; called. Method fns are closures and can capture the environment in
  ;; which proxy is called. Each method fn takes an additional implicit
  ;; first arg, which is bound to 'this. Note that while method fns can
  ;; be provided to override protected methods, they have no other access
  ;; to protected members, nor to super, as these capabilities cannot be
  ;; proxied.

  ;; The interfaces implemented below. The method names are deliberately our
  ;; own, so that no test depends on the name of an Object method, which
  ;; differs between Clojure and ClojureCLR.
  #?@(:bb []
      :default
      [(definterface ProxyExample
         (greeting [])
         (combine [left right])
         (missing []))

       (definterface ProxyOther
         (other []))

       (definterface ProxyOverloaded
         (overloaded [])
         (overloaded [value]))])

  (deftest test-proxy
    ;; Babashka's proxy accepts only Object and a fixed list of JDK classes, so
    ;; it supports neither arbitrary interfaces nor `definterface`.
    #?@(:bb []
        :default
        [(testing "interfaces are implemented, and Object is the default superclass"
           (let [prefix "hello "
                 instance (proxy [ProxyExample] []
                            ;; the body of a method fn closes over `prefix`
                            (greeting [] (str prefix "world"))
                            (combine [left right] [left right]))]
             (is (instance? ProxyExample instance))
             (is (instance? Object instance))
             (is (= "hello world" (.greeting instance)))
             (is (= [1 2] (.combine instance 1 2)))))

         (testing "the implicit first arg of a method fn is bound to the proxy"
           ;; `this` is not named in the params vector, it is added for us; a
           ;; method fn that does not need it simply does not mention it
           (let [instance (proxy [ProxyExample] []
                            (greeting [] this)
                            (combine [left right] [left right]))]
             (is (identical? instance (.greeting instance)))
             (is (= [1 2] (.combine instance 1 2)))))

         (testing "several interfaces can be implemented by one proxy"
           (let [instance (proxy [ProxyExample ProxyOther] []
                            (greeting [] :greeted)
                            (combine [left right] [left right])
                            (other [] :other))]
             (is (instance? ProxyExample instance))
             (is (instance? ProxyOther instance))
             (is (= :other (.other instance)))))

         (testing "a method fn may have one body per arity"
           (let [instance (proxy [ProxyOverloaded] []
                            (overloaded
                              ([] :zero)
                              ([value] [:one value])))]
             (is (= :zero (.overloaded instance)))
             (is (= [:one 42] (.overloaded instance 42)))))

         (testing "an interface method with no method fn throws when called"
           ;; The docstring names UnsupportedOperationException, but that is
           ;; not what every implementation throws, so only the throw is
           ;; asserted.
           (let [instance (proxy [ProxyExample] [])]
             (is (instance? ProxyExample instance))
             (is (p/thrown? (.missing instance)))))

         (testing "a superclass method with no method fn is inherited"
           ;; ex-message calls the superclass's getMessage, for which no
           ;; method fn is provided.
           (is (= "boom" (ex-message (proxy [Exception] ["boom"])))))

         (testing "a superclass and interfaces can be combined, with ctor args"
           (let [message "from the constructor"
                 instance (proxy [Exception ProxyOther] [message]
                            (other [] :implemented))]
             (is (instance? ProxyOther instance))
             ;; the args reached the superclass constructor
             (is (= message (ex-message instance)))
             (is (= :implemented (.other instance)))))

         (testing "a proxy method can create another proxy"
           (let [instance (proxy [ProxyOther] []
                            (other []
                              (.other (proxy [ProxyOther] []
                                        (other [] :inner)))))]
             (is (= :inner (.other instance)))))

         (testing "an exception thrown by a method propagates to the caller"
           (let [instance (proxy [ProxyOther] []
                            (other [] (throw (ex-info "failure" {}))))]
             (is (p/thrown? (.other instance)))))])))
