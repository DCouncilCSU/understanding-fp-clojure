(ns ufp.lesson06-test
  (:require [clojure.test :refer [deftest is testing]]
            [ufp.lesson06 :as l6]))

(deftest store-test
  (testing "creates store and puts items atomically"
    (let [s (l6/create-store)]
      (is (= {} @s))
      (is (= {:a 1} (l6/put-item! s :a 1)))
      (is (= {:a 1 :b 2} (l6/put-item! s :b 2)))
      (is (= {:a 1 :b 2} @s)))))

(deftest record-visit-test
  (testing "increments page counts safely"
    (let [stats (l6/create-store)]
      (is (= {"/home" 1} (l6/record-visit! stats "/home")))
      (is (= {"/home" 2} (l6/record-visit! stats "/home")))
      (is (= {"/home" 2 "/docs" 1} (l6/record-visit! stats "/docs"))))))

(deftest pop-task-test
  (testing "pops tasks FIFO and returns nil when empty"
    (let [q (atom [:t1 :t2])]
      (is (= :t1 (l6/pop-task! q)))
      (is (= [:t2] @q))
      (is (= :t2 (l6/pop-task! q)))
      (is (= [] @q))
      (is (nil? (l6/pop-task! q))))))
