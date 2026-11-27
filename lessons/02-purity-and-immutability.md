# Lesson 02: Pure Functions, Immutability, and Structural Sharing

> **FP Focus:** Purity, referential transparency, side-effect isolation, persistent data structures.  
> **Clojure Focus:** `defn`, multi-arity functions, variadic args, `fn`, `#()`, closures.  
> **Exercises:** [`src/ufp/lesson02.clj`](../src/ufp/lesson02.clj) | **Tests:** [`test/ufp/lesson02_test.clj`](../test/ufp/lesson02_test.clj)

---

## 1. What Is a Pure Function?

A function is **pure** if it satisfies two rules:

1. **Deterministic (same inputs → same output):** Its return value depends *only* on its arguments—not on global mutable state, random numbers, or the current clock.
2. **No observable side effects:** Calling it does not mutate external state, write to disk, print to the console, or fire network requests.

```clojure
;; Pure: depends only on `price` and `tax-rate`, changes nothing outside
(defn total-with-tax [price tax-rate]
  (* price (+ 1 tax-rate)))

;; Impure: depends on global mutable state or performs I/O
(def current-rate (atom 0.08))
(defn impure-total [price]
  (println "Calculating...")
  (* price (+ 1 @current-rate)))
```

### Referential Transparency
Because pure functions have no side effects and always return the same output for the same inputs, you can replace any pure function call with its resulting value without changing the meaning of the program. That property is called **referential transparency**.

Why does it matter in practice?
- **Fearless refactoring:** You can extract, inline, cache (memoize), or reorder pure expressions safely.
- **Trivial testing:** No mocks, stubs, or database fixtures—just pass inputs and assert outputs.
- **Safe concurrency:** Two threads calling a pure function on immutable data can never race or corrupt state.

---

## 2. Defining Functions with `defn`

`defn` binds a function to a symbol in the current namespace:

```clojure
(defn greet
  "Returns a friendly greeting for person-name."
  [person-name]
  (str "Hello, " person-name "!"))

(greet "Grace")
;; => "Hello, Grace!"
```

### Multi-Arity Functions
Instead of optional default parameters (`def f(x, y=10)`), Clojure functions can define multiple parameter lists in one `defn`, often delegating from the shorter arity to the fuller one:

```clojure
(defn greet
  "Greets a person, defaulting to \"World\"."
  ([] (greet "World"))
  ([person-name] (str "Hello, " person-name "!")))

(greet)         ;; => "Hello, World!"
(greet "Ada")   ;; => "Hello, Ada!"
```

### Variadic Functions (`&`)
Put `& rest-name` at the end of a parameter vector to collect any extra arguments into a sequence:

```clojure
(defn log-tags
  [prefix & tags]
  (str prefix ": " (count tags) " tags"))

(log-tags "item" :a :b :c)
;; => "item: 3 tags"
```

---

## 3. Anonymous Functions and Closures

Functions in Clojure are **first-class values**—you can create them without names, pass them to other functions, and return them from functions.

### `fn` and `#(...)` Shorthand

```clojure
;; Full anonymous function
(fn [x] (* x x))

;; Compact reader macro shorthand (`%` is the single argument, or `%1`, `%2`, `%&)
#(* % %)

;; Calling an anonymous function directly
((fn [x y] (+ x y)) 3 4)   ;; => 7
(#(+ %1 %2) 3 4)           ;; => 7
```

> **Tip:** Use `#(...)` only for short, single-expression functions, and never nest `#(...)` inside another `#(...)`. For anything multi-line or nested, use `(fn [...] ...)`.

### Closures
When a function is created inside another scope, it captures (closes over) the immutable bindings from that enclosing scope:

```clojure
(defn make-multiplier
  "Returns a function that multiplies its argument by factor."
  [factor]
  (fn [n] (* n factor)))

(def triple (make-multiplier 3))
(triple 10)
;; => 30
```

In imperative languages, closures over mutable loop variables are a notorious source of bugs. In Clojure, local bindings are **immutable**, so closures always capture a stable value.

---

## 4. Immutability Without Copying Everything: Structural Sharing

A common question from systems and OO programmers is:
> *"If every collection is immutable and returning a modified map creates a new map, isn't that horribly slow and memory-hungry?"*

No! Clojure uses **Persistent Data Structures** (32-way branching tries, invented/refined by Phil Bagwell and Rich Hickey).

Imagine a vector `[10 20 30 40]` stored as a shallow tree. When you append `50` with `(conj v 50)`:
- Clojure does **not** copy the whole array.
- It creates a tiny new root and copies only the path down to the affected leaf (`O(log32 N)`—effectively constant time, since even 1 billion elements is a tree of depth ~6!).
- **Every unchanged branch is shared** between the old version and the new version.

```clojure
(def v1 [10 20 30 40])
(def v2 (conj v1 50))

v1 ;; => [10 20 30 40]  (untouched!)
v2 ;; => [10 20 30 40 50]
```

Because nothing can ever mutate in place, sharing structure between `v1` and `v2` is 100% safe.

---

## 5. Memoization: Purity in Action

Because a pure function always returns the same output for the same inputs, Clojure's built-in `memoize` can wrap *any* pure function to cache its results automatically:

```clojure
(defn slow-square [n]
  ;; Imagine an expensive pure computation here
  (* n n))

(def fast-square (memoize slow-square))
```

Notice how dangerous `memoize` would be on an *impure* function (it would return stale data or skip needed side effects). Purity makes optimization safe and composable.

---

## 6. Exercises

Open [`src/ufp/lesson02.clj`](../src/ufp/lesson02.clj) and implement:

1. `clamp`: Multi-arity function `(clamp x)` defaulting to `[0, 1]` and `(clamp x low high)`.
2. `make-discount`: Closure returning a function that discounts a price by `rate`.
3. `apply-twice`: Takes a function `f` and value `x`, returning `(f (f x))`.
4. `compose-two`: Takes two single-argument functions `f` and `g`, returning a new function computing `(f (g x))`.

Run the tests with:
```bash
clj -M:test -e "(require 'ufp.lesson02-test) (clojure.test/run-tests 'ufp.lesson02-test)"
```
