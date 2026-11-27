(ns ufp.lesson08-test
  (:require [clojure.test :refer [deftest is testing]]
            [ufp.lesson08 :as l8]))

(deftest validate-entry-test
  (testing "accepts valid entries and rejects invalid ones with data"
    (is (= {:ok? true :value {:type :income :category :salary :amount 100}}
           (l8/validate-entry {:type :income :category :salary :amount 100})))
    (is (false? (:ok? (l8/validate-entry {:type :transfer :category :bank :amount 10}))))
    (is (false? (:ok? (l8/validate-entry {:type :expense :category "  " :amount 10}))))
    (is (false? (:ok? (l8/validate-entry {:type :expense :category :food :amount -5}))))))

(deftest apply-and-process-entry-test
  (testing "applies income and expenses purely"
    (let [r1 (l8/process-entry l8/empty-ledger {:type :income :category :salary :amount 1000})
          r2 (l8/process-entry (:value r1) {:type :expense :category :food :amount 45})
          r3 (l8/process-entry (:value r2) {:type :expense :category :food :amount 15})]
      (is (true? (:ok? r3)))
      (is (= 940 (:balance (:value r3))))
      (is (= {:food 60} (:by-category (:value r3))))
      (is (= 3 (count (:entries (:value r3))))))))

(deftest category-summary-test
  (testing "summarizes only :expense entries by category"
    (is (= {:food 60 :books 30}
           (l8/category-summary
             [{:type :income :category :salary :amount 1000}
              {:type :expense :category :food :amount 45}
              {:type :expense :category :books :amount 30}
              {:type :expense :category :food :amount 15}])))))

(deftest ledger-service-test
  (testing "coordinates validation and atomic state updates"
    (let [svc (l8/create-ledger-service)
          submit! (:submit! svc)]
      (is (true? (:ok? (submit! {:type :income :category :salary :amount 500}))))
      (is (false? (:ok? (submit! {:type :expense :category :food :amount 0}))))
      (is (true? (:ok? (submit! {:type :expense :category :food :amount 120}))))
      (is (= 380 (:balance @(:state svc))))
      (is (= {:food 120} (:by-category @(:state svc)))))))
