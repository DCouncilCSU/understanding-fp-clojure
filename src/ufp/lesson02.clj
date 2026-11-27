(ns ufp.lesson02)

(defn clamp
  "Clamps x into [low, high].
   Single-arity (clamp x) defaults to [0, 1]."
  ([x]
   ;; TODO: Delegate to 3-arity (clamp x 0 1)
   nil)
  ([x low high]
   ;; TODO: Clamp x between low and high using `min` and `max`
   nil))

(defn make-discount
  "Returns a pure function that takes a price and reduces it by rate
   (e.g., rate 0.20 reduces 100 to 80.0)."
  [rate]
  ;; TODO: Return a closure `(fn [price] ...)`
  (fn [_price] nil))

(defn apply-twice
  "Calls pure function f twice on x: (f (f x))."
  [f x]
  ;; TODO: Implement apply-twice
  nil)

(defn compose-two
  "Returns a new 1-arg function computing (f (g x))."
  [f g]
  ;; TODO: Return a closure calling f on (g x)
  (fn [_x] nil))

(comment
  (clamp 1.5)
  (clamp 15 0 10)
  (let [twenty-off (make-discount 0.2)]
    (twenty-off 100))
  (apply-twice inc 5)
  ((compose-two str inc) 41))
