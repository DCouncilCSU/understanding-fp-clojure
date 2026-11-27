(ns ufp.lesson03-test
  (:require [clojure.test :refer [deftest is testing]]
            [ufp.lesson03 :as l3]))

(deftest increment-score-test
  (testing "increments existing and missing player scores without mutating input"
    (let [board {:ada {:score 10}}]
      (is (= {:ada {:score 15}} (l3/increment-score board :ada 5)))
      (is (= {:ada {:score 10}} board))
      (is (= {:ada {:score 10} :grace {:score 3}}
             (l3/increment-score board :grace 3))))))

(deftest summarize-order-test
  (testing "formats order with explicit and default customer"
    (is (= "Order #101 for Ada: $49.5"
           (l3/summarize-order {:id 101 :customer "Ada" :total 49.5})))
    (is (= "Order #102 for Guest: $12"
           (l3/summarize-order {:id 102 :total 12})))))

(deftest add-unique-tag-test
  (testing "adds tags into a set, creating it if absent"
    (is (= {:title "FP" :tags #{:clojure}}
           (l3/add-unique-tag {:title "FP"} :clojure)))
    (is (= {:title "FP" :tags #{:clojure :lisp}}
           (-> {:title "FP" :tags #{:clojure}}
               (l3/add-unique-tag :lisp)
               (l3/add-unique-tag :clojure))))))

(deftest swap-ends-test
  (testing "swaps first and last elements"
    (is (= [] (l3/swap-ends [])))
    (is (= [42] (l3/swap-ends [42])))
    (is (= [2 1] (l3/swap-ends [1 2])))
    (is (= [4 2 3 1] (l3/swap-ends [1 2 3 4])))))
