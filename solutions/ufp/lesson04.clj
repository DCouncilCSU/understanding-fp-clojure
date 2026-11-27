(ns ufp.lesson04
  (:require [clojure.string :as str]))

(defn paid-revenue
  "Returns the sum of :amount for all orders whose :status is :paid."
  [orders]
  (->> orders
       (filter #(= :paid (:status %)))
       (map :amount)
       (reduce + 0)))

(defn active-user-emails
  "Given a collection of user maps {:active? bool :email str-or-nil},
   returns a vector of trimmed, lowercased emails for active users who have a non-blank email."
  [users]
  (->> users
       (filter :active?)
       (keep :email)
       (remove str/blank?)
       (map (comp str/lower-case str/trim))
       vec))

(defn index-by
  "Returns a map indexing each item in coll by (f item).
   Implemented with `reduce`."
  [f coll]
  (reduce (fn [acc item]
            (assoc acc (f item) item))
          {}
          coll))

(defn word-lengths
  "Given a sentence string, splits on whitespace and returns a map of {word length}.
   Blank strings return {}."
  [sentence]
  (if (str/blank? sentence)
    {}
    (->> (str/split (str/trim sentence) #"\s+")
         (reduce (fn [acc w] (assoc acc w (count w))) {}))))
