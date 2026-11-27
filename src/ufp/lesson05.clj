(ns ufp.lesson05)

(defn factorial
  "Computes n! in constant stack space using loop/recur and BigInt (1N).
   Assumes n >= 0."
  [n]
  ;; TODO: Use `loop` and `recur` starting accumulator at 1N
  nil)

(defn my-reduce
  "Re-implements (reduce f init coll) using loop/recur."
  [f init coll]
  ;; TODO: Walk `seq` of coll with `loop`/`recur`
  nil)

(defn collatz-seq
  "Returns a vector of the Collatz sequence starting at positive integer n and ending at 1:
   - if n is even: n / 2
   - if n is odd:  3n + 1"
  [n]
  ;; TODO: Use `loop`/`recur` (or `iterate` + `take-while`)
  nil)

(defn take-until-sum
  "Collects leading elements from xs into a vector while the running sum
   stays <= limit. Stops before including an element that would exceed limit."
  [limit xs]
  ;; TODO: Use `loop`/`recur`
  nil)

(comment
  (factorial 5)
  (factorial 30)
  (my-reduce + 0 [1 2 3 4])
  (collatz-seq 6)
  (take-until-sum 10 [3 4 2 5 1]))
