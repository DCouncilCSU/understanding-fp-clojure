# Lesson 05: Recursion, Tail Calls, and Lazy Sequences

> **FP Focus:** Iteration without mutable counters; tail recursion vs. stack frames; lazy evaluation and infinite streams.  
> **Clojure Focus:** `loop`/`recur`, `lazy-seq`, `range`, `iterate`, `take`, `drop`, `doall`, `doseq`.  
> **Exercises:** [`src/ufp/lesson05.clj`](../src/ufp/lesson05.clj) | **Tests:** [`test/ufp/lesson05_test.clj`](../test/ufp/lesson05_test.clj)

---

## 1. Iteration Without Mutable Loop Variables

In Lesson 04, we saw that most loops are `map`, `filter`, or `reduce`. What about algorithms that truly need step-by-step state transitions (like `while` loops, binary search, or state machines) without mutating variables?

In functional programming, iteration is expressed through **recursion**: a function calls itself with updated values until reaching a **base case**.

```clojure
;; Naive recursive sum (consumes one stack frame per element!)
(defn sum-naive [xs]
  (if (empty? xs)
    0
    (+ (first xs) (sum-naive (rest xs)))))
```

### The JVM Stack Problem
Because the JVM does not perform automatic Tail-Call Optimization (TCO), calling `sum-naive` on 100,000 elements throws a `StackOverflowError`. Notice *why*: `(sum-naive (rest xs))` is **not** in tail position—after it returns, Clojure still has to add `(first xs)`.

---

## 2. Constant-Space Recursion with `loop` and `recur`

Clojure solves stack overflow explicitly with `recur`:
- `recur` jumps directly back to the nearest enclosing `fn` or `loop` **without allocating a new stack frame**.
- The compiler **verifies** that `recur` is in strict **tail position** (the very last operation on that execution path). If it isn't, you get a compile error instead of a surprise `StackOverflowError` in production!

```clojure
(defn sum-tail [xs]
  (loop [remaining xs
         acc       0]
    (if (empty? remaining)
      acc
      (recur (rest remaining) (+ acc (first remaining))))))

(sum-tail (range 100000))
;; => 4999950000 (runs in constant stack space!)
```

You can also use `recur` directly inside a `defn` without `loop`:

```clojure
(defn countdown
  ([n] (countdown n []))
  ([n acc]
   (if (<= n 0)
     acc
     (recur (dec n) (conj acc n)))))

(countdown 4)
;; => [4 3 2 1]
```

> **Rule of Thumb:** Reach for `map`/`filter`/`reduce` first. Use `loop`/`recur` when you need custom termination (like early exit, two pointers, or non-linear stepping).

---

## 3. Lazy Sequences: Compute Only What You Need

Suppose you want the squares of the first 5 even numbers greater than 100:

```clojure
(->> (range)              ;; infinite sequence: 0, 1, 2, 3, ...
     (filter #(> % 100))
     (filter even?)
     (map #(* % %))
     (take 5))
;; => (10404 10816 11236 11664 12100)
```

How did `(range)` not freeze the program?

Because `range`, `map`, `filter`, `iterate`, and `repeat` return **lazy sequences** (`LazySeq`). A lazy sequence doesn't compute its elements upfront—it stores a recipe for producing the *next* element on demand when consumed (e.g., by `take`, `first`, or `reduce`).

### Infinite Generators
- `(range)` → `0, 1, 2, ...`
- `(repeat :x)` → `:x, :x, :x, ...`
- `(repeatedly rand)` → calls a 0-arg function lazily on each step
- `(iterate f x)` → `x, (f x), (f (f x)), ...`

```clojure
;; Powers of 2
(take 6 (iterate #(* 2 %) 1))
;; => (1 2 4 8 16 32)
```

### Writing Your Own Lazy Sequence with `lazy-seq`
Wrap recursive sequence construction in `lazy-seq` so it pauses until requested and doesn't blow the stack:

```clojure
(defn fibs
  "Infinite lazy sequence of Fibonacci numbers."
  ([] (fibs 0N 1N))
  ([a b]
   (lazy-seq
     (cons a (fibs b (+ a b))))))

(take 8 (fibs))
;; => (0N 1N 1N 2N 3N 5N 8N 13N)
```

---

## 4. Laziness Traps to Watch Out For

1. **Never put side effects inside `map`!**
   ```clojure
   ;; BUG: `map` is lazy—if nobody consumes the result, nothing prints!
   (map println ["a" "b" "c"])
   ```
   Use **`doseq`** (or `run!`) when your goal is executing side effects over a collection:
   ```clojure
   (doseq [x ["a" "b" "c"]]
     (println x))
   ```

2. **Forcing realization (`doall` / `vec`):**
   If you *must* realize a lazy sequence before leaving a scope (e.g., before closing a file handle or database connection), convert it eagerly with `(vec xs)` or `(doall xs)`.

3. **Chunking:**
   Clojure realizes many lazy sequences in chunks of 32 elements for efficiency. Don't rely on element-by-element side-effect timing inside lazy pipelines.

---

## 5. Exercises

Open [`src/ufp/lesson05.clj`](../src/ufp/lesson05.clj) and implement:

1. `factorial`: Constant-space tail-recursive factorial using `loop`/`recur` (use BigInt `1N` so large factorials don't overflow).
2. `my-reduce`: Re-implement `(my-reduce f init coll)` yourself using `loop`/`recur`.
3. `collatz-seq`: Generate the lazy or finite Collatz sequence starting at `n` and ending at `1` (`n -> n/2` if even, `3n + 1` if odd).
4. `take-until-sum`: Using `loop`/`recur`, collect elements from `xs` until adding the next element would exceed `limit`.

Run the tests with:
```bash
clj -M:test -e "(require 'ufp.lesson05-test) (clojure.test/run-tests 'ufp.lesson05-test)"
```
