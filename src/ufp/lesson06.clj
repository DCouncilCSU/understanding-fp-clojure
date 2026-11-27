(ns ufp.lesson06)

(defn create-store
  "Creates and returns a new atom initialized with initial-map (defaults to {})."
  ([] (create-store {}))
  ([initial-map]
   ;; TODO: Return (atom initial-map)
   nil))

(defn put-item!
  "Atomically stores k -> v in store atom and returns the updated map."
  [store k v]
  ;; TODO: Use `swap!` and `assoc`
  nil)

(defn record-visit!
  "Atomically increments the visit count for page inside stats-atom.
   Missing keys start at 0 before incrementing. Returns the updated map."
  [stats-atom page]
  ;; TODO: Use `swap!`, `update`, and `(fnil inc 0)`
  nil)

(defn pop-task!
  "Atomically removes and returns the first task from a vector-backed queue-atom.
   Returns nil if the queue is empty."
  [queue-atom]
  ;; TODO: Hint: `(let [[old _] (swap-vals! queue-atom #(if (seq %) (subvec % 1) %))] (first old))`
  nil)

(comment
  (let [s (create-store)]
    (put-item! s :theme :dark)
    @s)
  (let [q (atom [:t1 :t2])]
    [(pop-task! q) @q]))
