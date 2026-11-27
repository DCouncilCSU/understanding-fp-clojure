(ns ufp.lesson02)

(defn clamp
  "Clamps x into [low, high].
   Single-arity (clamp x) defaults to [0, 1]."
  ([x]
   (clamp x 0 1))
  ([x low high]
   (-> x (max low) (min high))))

(defn make-discount
  "Returns a pure function that takes a price and reduces it by rate
   (e.g., rate 0.20 reduces 100 to 80.0)."
  [rate]
  (fn [price]
    (* price (- 1.0 rate))))

(defn apply-twice
  "Calls pure function f twice on x: (f (f x))."
  [f x]
  (f (f x)))

(defn compose-two
  "Returns a new 1-arg function computing (f (g x))."
  [f g]
  (fn [x]
    (f (g x))))
