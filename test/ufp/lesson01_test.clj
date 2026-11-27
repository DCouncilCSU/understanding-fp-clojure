(ns ufp.lesson01-test
  (:require [clojure.test :refer [deftest is testing]]
            [ufp.lesson01 :as l1]))

(deftest circle-area-test
  (testing "computes pi * r^2"
    (is (= 0.0 (l1/circle-area 0)))
    (is (< (Math/abs (- Math/PI (l1/circle-area 1))) 1e-9))
    (is (< (Math/abs (- (* 4 Math/PI) (l1/circle-area 2))) 1e-9))))

(deftest classify-temperature-test
  (testing "temperature thresholds"
    (is (= :freezing (l1/classify-temperature 20)))
    (is (= :cold (l1/classify-temperature 32)))
    (is (= :cold (l1/classify-temperature 59)))
    (is (= :mild (l1/classify-temperature 60)))
    (is (= :mild (l1/classify-temperature 79)))
    (is (= :hot (l1/classify-temperature 80)))))

(deftest safe-divide-test
  (testing "divides when non-zero and returns nil on zero"
    (is (= 5 (l1/safe-divide 10 2)))
    (is (= 1/3 (l1/safe-divide 1 3)))
    (is (nil? (l1/safe-divide 10 0)))))

(deftest shipping-cost-test
  (testing "shipping cost tiers"
    (is (= 0 (l1/shipping-cost 10 true)))
    (is (= 0 (l1/shipping-cost 50 false)))
    (is (= 4.99 (l1/shipping-cost 20 false)))
    (is (= 4.99 (l1/shipping-cost 49.99 false)))
    (is (= 7.99 (l1/shipping-cost 19.99 false)))))
