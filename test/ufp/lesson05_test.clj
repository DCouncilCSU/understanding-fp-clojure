(ns ufp.lesson05-test
  (:require [clojure.test :refer [deftest is testing]]
            [ufp.lesson05 :as l5]))

(deftest factorial-test
  (testing "computes factorial without stack overflow"
    (is (= 1N (l5/factorial 0)))
    (is (= 1N (l5/factorial 1)))
    (is (= 120N (l5/factorial 5)))
    (is (= 265252859812191058636308480000000N (l5/factorial 30)))))

(deftest my-reduce-test
  (testing "reduces sequences identically to clojure.core/reduce"
    (is (= 10 (l5/my-reduce + 0 [1 2 3 4])))
    (is (= 0 (l5/my-reduce + 0 [])))
    (is (= [3 2 1] (l5/my-reduce conj [] '(1 2 3))))))

(deftest collatz-seq-test
  (testing "produces Collatz sequences ending at 1"
    (is (= [1] (l5/collatz-seq 1)))
    (is (= [6 3 10 5 16 8 4 2 1] (l5/collatz-seq 6)))))

(deftest take-until-sum-test
  (testing "collects prefix staying within limit"
    (is (= [3 4 2] (l5/take-until-sum 10 [3 4 2 5 1])))
    (is (= [] (l5/take-until-sum 2 [3 4 2])))
    (is (= [1 2 3] (l5/take-until-sum 10 [1 2 3])))))
