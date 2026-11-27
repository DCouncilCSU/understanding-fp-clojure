(ns ufp.lesson03)

(defn increment-score
  "Given a scoreboard map (e.g. {:ada {:score 10}}) and a player key,
   returns a new scoreboard with that player's :score incremented by delta.
   If the player has no :score yet, treat it as 0."
  [scoreboard player delta]
  (update-in scoreboard [player :score] (fnil + 0) delta))

(defn summarize-order
  "Destructures an order map {:id :customer :total} (defaulting :customer to \"Guest\")
   and returns \"Order #<id> for <customer>: $<total>\"."
  [{:keys [id customer total] :or {customer "Guest"}}]
  (str "Order #" id " for " customer ": $" total))

(defn add-unique-tag
  "Adds tag to the :tags set inside post map.
   Creates a new set if :tags is missing or nil."
  [post tag]
  (update post :tags (fnil conj #{}) tag))

(defn swap-ends
  "Returns a new vector with the first and last elements swapped.
   If v has fewer than 2 elements, returns v unchanged (as a vector)."
  [v]
  (let [v (vec v)
        n (count v)]
    (if (< n 2)
      v
      (let [last-idx (dec n)]
        (-> v
            (assoc 0 (nth v last-idx))
            (assoc last-idx (nth v 0)))))))
