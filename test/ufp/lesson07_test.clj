(ns ufp.lesson07-test
  (:require [clojure.test :refer [deftest is testing]]
            [ufp.lesson07 :as l7]))

(deftest format-event-test
  (testing "dispatches on :type"
    (is (= "Click on #buy" (l7/format-event {:type :click :target "#buy"})))
    (is (= "Purchase of $42" (l7/format-event {:type :purchase :amount 42})))
    (is (= "Unknown event" (l7/format-event {:type :hover})))))

(deftest describable-test
  (testing "extends built-in types and UserRecord"
    (is (= "string(len=7)" (l7/describe "clojure")))
    (is (= "integer(42)" (l7/describe 42)))
    (is (= "vector(count=3)" (l7/describe [1 2 3])))
    (is (= "user(ada:admin)" (l7/describe (l7/->UserRecord "ada" :admin))))))

(deftest route-request-test
  (testing "dispatches on method and path"
    (is (= {:status 200 :body "ok"}
           (l7/route-request {:method :get :path "/health"})))
    (is (= {:status 201 :body "created"}
           (l7/route-request {:method :post :path "/orders"})))
    (is (= {:status 404 :body "not found"}
           (l7/route-request {:method :delete :path "/orders"})))))
