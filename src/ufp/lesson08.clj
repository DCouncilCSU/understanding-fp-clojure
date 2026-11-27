(ns ufp.lesson08
  (:require [clojure.string :as str]))

(def empty-ledger
  {:balance     0
   :entries     []
   :by-category {}})

(defn validate-entry
  "Validates an entry map {:type :category :amount}.
   Rules:
   - :type must be :income or :expense
   - :category must be a keyword or non-blank string
   - :amount must be a positive number
   Returns {:ok? true :value entry} or {:ok? false :error <keyword> :details <map>}."
  [entry]
  ;; TODO: Validate each field and return tagged result map
  nil)

(defn apply-entry
  "Pure state transition: applies a valid entry to ledger, returning a new ledger.
   - :income adds :amount to :balance
   - :expense subtracts :amount from :balance and adds :amount under [:by-category (:category entry)]
   Appends entry to :entries."
  [ledger entry]
  ;; TODO: Return updated ledger map
  nil)

(defn process-entry
  "Validates raw-entry and, if valid, applies it to ledger.
   Returns {:ok? true :value new-ledger} or {:ok? false :error ...}."
  [ledger raw-entry]
  ;; TODO: Compose validate-entry and apply-entry
  nil)

(defn category-summary
  "Given a sequence of valid entries, returns a map of {category total-expense}
   summing only :expense entries."
  [entries]
  ;; TODO: Implement using `->>` or `transduce`
  nil)

(defn create-ledger-service
  "Imperative shell: returns a map {:state <atom> :submit! <fn>}
   where (submit! raw-entry) validates and atomically updates :state if valid,
   returning {:ok? true :value new-ledger} or {:ok? false :error ...}."
  ([] (create-ledger-service empty-ledger))
  ([initial-ledger]
   ;; TODO: Hold state in an atom and coordinate validation + swap!
   nil))

(comment
  (let [svc (create-ledger-service)]
    ((:submit! svc) {:type :income :category :salary :amount 1000})
    ((:submit! svc) {:type :expense :category :food :amount 45})
    @(:state svc)))
