(ns ufp.lesson04-test
  (:require [clojure.test :refer [deftest is testing]]
            [ufp.lesson04 :as l4]))

(deftest paid-revenue-test
  (testing "sums only :paid orders"
    (is (= 0 (l4/paid-revenue [])))
    (is (= 35 (l4/paid-revenue [{:status :paid :amount 10}
                                {:status :pending :amount 100}
                                {:status :paid :amount 25}
                                {:status :refunded :amount 5}])))))

(deftest active-user-emails-test
  (testing "filters active users with non-blank emails and normalizes"
    (is (= ["ada@example.com" "lin@example.com"]
           (l4/active-user-emails
             [{:active? true :email "  Ada@Example.COM "}
              {:active? false :email "inactive@example.com"}
              {:active? true :email nil}
              {:active? true :email "   "}
              {:active? true :email "lin@example.com"}])))))

(deftest index-by-test
  (testing "indexes maps by key function"
    (is (= {1 {:id 1 :name "Ada"}
            2 {:id 2 :name "Grace"}}
           (l4/index-by :id [{:id 1 :name "Ada"} {:id 2 :name "Grace"}])))))

(deftest word-lengths-test
  (testing "builds word->length map"
    (is (= {} (l4/word-lengths "   ")))
    (is (= {"clojure" 7 "is" 2 "fun" 3}
           (l4/word-lengths "  clojure   is fun ")))))
