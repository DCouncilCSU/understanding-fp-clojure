(ns ufp.lesson03)

(defn increment-score
  "Given a scoreboard map (e.g. {:ada {:score 10}}) and a player key,
   returns a new scoreboard with that player's :score incremented by delta.
   If the player has no :score yet, treat it as 0."
  [scoreboard player delta]
  ;; TODO: Use `update-in` with `(fnil + 0)`
  nil)

(defn summarize-order
  "Destructures an order map {:id :customer :total} (defaulting :customer to \"Guest\")
   and returns \"Order #<id> for <customer>: $<total>\"."
  [order]
  ;; TODO: Destructure order in the parameter list or a `let`
  nil)

(defn add-unique-tag
  "Adds tag to the :tags set inside post map.
   Creates a new set if :tags is missing or nil."
  [post tag]
  ;; TODO: Use `update` with `(fnil conj #{})`
  nil)

(defn swap-ends
  "Returns a new vector with the first and last elements swapped.
   If v has fewer than 2 elements, returns v unchanged (as a vector)."
  [v]
  ;; TODO: Handle count < 2, otherwise swap index 0 and (dec (count v))
  nil)

(comment
  (increment-score {:ada {:score 10}} :ada 5)
  (increment-score {} :grace 3)
  (summarize-order {:id 42 :total 19.5})
  (add-unique-tag {:title "FP"} :clojure)
  (swap-ends [1 2 3 4]))
