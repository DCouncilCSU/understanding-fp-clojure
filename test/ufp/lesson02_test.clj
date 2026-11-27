(ns ufp.lesson02-test
  (:require [clojure.test :refer [deftest is testing]]
            [ufp.lesson02 :as l2]))

(deftest clamp-test
  (testing "single-arity defaults to [0, 1]"
    (is (= 0 (l2/clamp -0.5)))
    (is (= 0.5 (l2/clamp 0.5)))
    (is (= 1 (l2/clamp 2))))
  (testing "three-arity clamps to [low, high]"
    (is (= 10 (l2/clamp 5 10 20)))
    (is (= 15 (l2/clamp 15 10 20)))
    (is (= 20 (l2/clamp 25 10 20)))))

(deftest make-discount-test
  (testing "returns a pure discount closure"
    (let [twenty-off (l2/make-discount 0.20)
          half-off   (l2/make-discount 0.50)]
      (is (< (Math/abs (- 80.0 (twenty-off 100))) 1e-9))
      (is (< (Math/abs (- 25.0 (half-off 50))) 1e-9)))))

(deftest apply-twice-test
  (testing "applies f twice"
    (is (= 7 (l2/apply-twice inc 5)))
    (is (= 16 (l2/apply-twice #(* 2 %) 4)))))

(deftest compose-two-test
  (testing "composes f after g"
    (let [f (l2/compose-two str inc)]
      (is (= "42" (f 41))))
    (let [g (l2/compose-two #(* % 10) #(+ % 3))]
      (is (= 50 (g 2))))))
