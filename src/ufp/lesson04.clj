(ns ufp.lesson04
  (:require [clojure.string :as str]))

(defn paid-revenue
  "Returns the sum of :amount for all orders whose :status is :paid."
  [orders]
  ;; TODO: Use `->>`, `filter`, `map`, `reduce`
  nil)

(defn active-user-emails
  "Given a collection of user maps {:active? bool :email str-or-nil},
   returns a vector of trimmed, lowercased emails for active users who have a non-blank email."
  [users]
  ;; TODO: Use `->>`, `filter`, `keep`, `str/trim`, `str/lower-case`, `vec`
  nil)

(defn index-by
  "Returns a map indexing each item in coll by (f item).
   Implemented with `reduce`."
  [f coll]
  ;; TODO: Use `reduce`
  nil)

(defn word-lengths
  "Given a sentence string, splits on whitespace and returns a map of {word length}.
   Blank strings return {}."
  [sentence]
  ;; TODO: Handle blank input, split with `str/split`, map into `{word (count word)}`
  nil)

(comment
  (paid-revenue [{:status :paid :amount 10} {:status :pending :amount 50} {:status :paid :amount 15}])
  (active-user-emails [{:active? true :email "  Ada@Example.COM "} {:active? false :email "x@y.com"} {:active? true}])
  (index-by :id [{:id 1 :name "Ada"} {:id 2 :name "Lin"}])
  (word-lengths "clojure makes data simple"))
