(ns ufp.lesson01)

(defn circle-area
  "Returns the area of a circle with radius r (pi * r^2)."
  [r]
  (let [r-squared (* r r)]
    (* Math/PI r-squared)))

(defn classify-temperature
  "Classifies temperature t (in Fahrenheit):
   - t < 32   => :freezing
   - t < 60   => :cold
   - t < 80   => :mild
   - otherwise => :hot"
  [t]
  (cond
    (< t 32) :freezing
    (< t 60) :cold
    (< t 80) :mild
    :else    :hot))

(defn safe-divide
  "Returns (/ a b) if b is non-zero, or nil when b is zero."
  [a b]
  (when-not (zero? b)
    (/ a b)))

(defn shipping-cost
  "Calculates shipping cost for an order:
   - 0 if member? is true or subtotal >= 50
   - 4.99 if subtotal >= 20
   - 7.99 otherwise"
  [subtotal member?]
  (cond
    (or member? (>= subtotal 50)) 0
    (>= subtotal 20)              4.99
    :else                         7.99))
