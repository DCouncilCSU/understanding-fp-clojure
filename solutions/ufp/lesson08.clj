(ns ufp.lesson08
  (:require [clojure.string :as str]))

(def empty-ledger
  {:balance     0
   :entries     []
   :by-category {}})

(defn- valid-category? [cat]
  (or (keyword? cat)
      (and (string? cat) (not (str/blank? cat)))))

(defn validate-entry
  "Validates an entry map {:type :category :amount}."
  [{:keys [type category amount] :as entry}]
  (cond
    (not (#{:income :expense} type))
    {:ok? false :error :invalid-type :details {:type type}}

    (not (valid-category? category))
    {:ok? false :error :invalid-category :details {:category category}}

    (not (and (number? amount) (pos? amount)))
    {:ok? false :error :invalid-amount :details {:amount amount}}

    :else
    {:ok? true :value entry}))

(defn apply-entry
  "Pure state transition: applies a valid entry to ledger, returning a new ledger."
  [ledger {:keys [type category amount] :as entry}]
  (let [next-ledger (-> ledger
                        (update :entries conj entry)
                        (update :balance (if (= type :income) + -) amount))]
    (if (= type :expense)
      (update-in next-ledger [:by-category category] (fnil + 0) amount)
      next-ledger)))

(defn process-entry
  "Validates raw-entry and, if valid, applies it to ledger."
  [ledger raw-entry]
  (let [{:keys [ok? value] :as validation} (validate-entry raw-entry)]
    (if ok?
      {:ok? true :value (apply-entry ledger value)}
      validation)))

(defn category-summary
  "Given a sequence of valid entries, returns a map of {category total-expense}."
  [entries]
  (transduce
    (filter #(= :expense (:type %)))
    (completing
      (fn [acc {:keys [category amount]}]
        (update acc category (fnil + 0) amount)))
    {}
    entries))

(defn create-ledger-service
  "Imperative shell: returns {:state atom :submit! fn}."
  ([] (create-ledger-service empty-ledger))
  ([initial-ledger]
   (let [state (atom initial-ledger)]
     {:state state
      :submit! (fn [raw-entry]
                 (let [{:keys [ok? value] :as validation} (validate-entry raw-entry)]
                   (if ok?
                     {:ok? true :value (swap! state apply-entry value)}
                     validation)))})))
