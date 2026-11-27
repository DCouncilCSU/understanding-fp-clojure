(ns ufp.lesson01)

(defn circle-area
  "Returns the area of a circle with radius r (pi * r^2)."
  [r]
  ;; TODO: Use `let` and `Math/PI`
  nil)

(defn classify-temperature
  "Classifies temperature t (in Fahrenheit):
   - t < 32   => :freezing
   - t < 60   => :cold
   - t < 80   => :mild
   - otherwise => :hot"
  [t]
  ;; TODO: Use `cond`
  nil)

(defn safe-divide
  "Returns (/ a b) if b is non-zero, or nil when b is zero."
  [a b]
  ;; TODO: Use `when` or `if`
  nil)

(defn shipping-cost
  "Calculates shipping cost for an order:
   - 0 if member? is true or subtotal >= 50
   - 4.99 if subtotal >= 20
   - 7.99 otherwise"
  [subtotal member?]
  ;; TODO: Use `cond` and `or`
  nil)

(comment
  ;; Try evaluating expressions here in your REPL:
  (circle-area 2)
  (classify-temperature 72)
  (safe-divide 10 0)
  (shipping-cost 35 false))
