(ns ufp.lesson06)

(defn create-store
  "Creates and returns a new atom initialized with initial-map (defaults to {})."
  ([] (create-store {}))
  ([initial-map]
   (atom initial-map)))

(defn put-item!
  "Atomically stores k -> v in store atom and returns the updated map."
  [store k v]
  (swap! store assoc k v))

(defn record-visit!
  "Atomically increments the visit count for page inside stats-atom.
   Missing keys start at 0 before incrementing. Returns the updated map."
  [stats-atom page]
  (swap! stats-atom update page (fnil inc 0)))

(defn pop-task!
  "Atomically removes and returns the first task from a vector-backed queue-atom.
   Returns nil if the queue is empty."
  [queue-atom]
  (let [[old _] (swap-vals! queue-atom
                            (fn [q]
                              (if (seq q)
                                (subvec q 1)
                                q)))]
    (first old)))
