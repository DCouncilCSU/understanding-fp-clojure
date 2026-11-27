(ns ufp.lesson05)

(defn factorial
  "Computes n! in constant stack space using loop/recur and BigInt (1N).
   Assumes n >= 0."
  [n]
  (loop [k   n
         acc 1N]
    (if (<= k 1)
      acc
      (recur (dec k) (* acc k)))))

(defn my-reduce
  "Re-implements (reduce f init coll) using loop/recur."
  [f init coll]
  (loop [s   (seq coll)
         acc init]
    (if-not s
      acc
      (recur (next s) (f acc (first s))))))

(defn collatz-seq
  "Returns a vector of the Collatz sequence starting at positive integer n and ending at 1:
   - if n is even: n / 2
   - if n is odd:  3n + 1"
  [n]
  (loop [curr n
         acc  []]
    (let [next-acc (conj acc curr)]
      (if (= curr 1)
        next-acc
        (recur (if (even? curr)
                 (/ curr 2)
                 (inc (* 3 curr)))
               next-acc)))))

(defn take-until-sum
  "Collects leading elements from xs into a vector while the running sum
   stays <= limit. Stops before including an element that would exceed limit."
  [limit xs]
  (loop [s     (seq xs)
         total 0
         acc   []]
    (if-not s
      acc
      (let [x         (first s)
            new-total (+ total x)]
        (if (> new-total limit)
          acc
          (recur (next s) new-total (conj acc x)))))))
