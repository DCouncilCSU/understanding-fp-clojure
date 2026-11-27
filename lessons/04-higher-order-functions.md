# Lesson 04: Higher-Order Functions and Sequence Pipelines

> **FP Focus:** Replacing imperative loops with composable transformations (`map`, `filter`, `reduce`) and function composition.  
> **Clojure Focus:** The `seq` abstraction, `map`, `filter`, `remove`, `reduce`, `keep`, `group-by`, `->`, `->>`, `comp`, `partial`.  
> **Exercises:** [`src/ufp/lesson04.clj`](../src/ufp/lesson04.clj) | **Tests:** [`test/ufp/lesson04_test.clj`](../test/ufp/lesson04_test.clj)

---

## 1. Loops Are Usually Three Patterns in Disguise

In imperative code, you write `for` loops for almost everything:

```python
# Python: filter + transform + aggregate in one loop
total = 0
for order in orders:
    if order["status"] == "paid":
        total += order["amount"] * 1.1
```

In functional programming, we break loops into **small, reusable higher-order functions** (functions that accept or return other functions):

- **Transform** every element → `map`
- **Select** matching elements → `filter` / `remove`
- **Aggregate** into a single value → `reduce`

```clojure
(reduce + 0
  (map #(* (:amount %) 1.1)
    (filter #(= :paid (:status %)) orders)))
```

*(Don't worry about the nesting here—in Section 4 we'll turn this into a crystal-clear top-to-bottom pipeline using `->>`!)*

---

## 2. The Sequence (`seq`) Abstraction

Why do `map`, `filter`, `first`, `rest`, and `reduce` work on vectors, lists, sets, maps, and even strings?

Because Clojure has a unified **sequence (`seq`) abstraction**:
- `(seq coll)` returns a logical list view of `coll`, or **`nil` if `coll` is empty**.
- Calling `(seq {:a 1 :b 2})` yields pairs (map entries): `([:a 1] [:b 2])`.
- Calling `(seq "abc")` yields characters: `(\a \b \c)`.
- Calling `(seq [])` yields `nil`.

That is why checking non-emptiness in idiomatic Clojure is simply:

```clojure
(when (seq items)
  (first items))
```

---

## 3. Core Sequence Transformers

### `map` — Transform Each Element
```clojure
(map inc [1 2 3])                  ;; => (2 3 4)
(map :name [{:name "A"} {:name "B"}]) ;; => ("A" "B")

;; Multi-collection map stops at the shortest collection!
(map + [1 2 3] [10 20 30])         ;; => (11 22 33)
```

### `filter`, `remove`, and `keep`
```clojure
(filter even? [1 2 3 4 5])         ;; => (2 4)
(remove even? [1 2 3 4 5])         ;; => (1 3 5)

;; `keep` applies a function and drops `nil` results (like filter + map!)
(keep :email [{:name "A" :email "a@x.com"} {:name "B"}])
;; => ("a@x.com")
```

### `reduce` — The Universal Fold
`reduce` walks a collection with an accumulator: `(reduce f init coll)`.
Each step calls `(f accumulator element)` to produce the next accumulator:

```clojure
(reduce + 0 [1 2 3 4])
;; Step 1: (+ 0 1) => 1
;; Step 2: (+ 1 2) => 3
;; Step 3: (+ 3 3) => 6
;; Step 4: (+ 6 4) => 10
```

`reduce` isn't just for numbers—you can build maps, sets, or summaries with it:

```clojure
;; Index users by :id
(reduce (fn [acc user] (assoc acc (:id user) user))
        {}
        [{:id 1 :name "Ada"} {:id 2 :name "Grace"}])
;; => {1 {:id 1, :name "Ada"}, 2 {:id 2, :name "Grace"}}
```

### Handy Batteries-Included Aggregators
Before writing a custom `reduce`, check if Clojure already has it:
- `(group-by :role users)` → `{:admin [...], :member [...]}`
- `(frequencies [:a :b :a :c :a])` → `{:a 3, :b 1, :c 1}`
- `(some even? [1 3 4 5])` → `true` (returns first truthy result, or `nil`)
- `(every? pos? [1 2 3])` → `true`

---

## 4. Threading Macros: Readable Data Pipelines

Deeply nested calls read inside-out. **Threading macros** rewrite nested calls into a linear pipeline:

### Thread-First (`->`): Inserts Result as the **First** Argument
Best for transforming a single map or value with `assoc`, `update`, `str`, etc.:

```clojure
;; Without ->
(assoc (update {:name "ada" :score 10} :score + 5) :active true)

;; With ->
(-> {:name "ada" :score 10}
    (update :score + 5)
    (assoc :active true))
;; => {:name "ada", :score 15, :active true}
```

### Thread-Last (`->>`): Inserts Result as the **Last** Argument
Best for sequence pipelines (`map`, `filter`, `remove`, `reduce`), because sequence functions always take the collection as their **last** argument!

```clojure
(->> orders
     (filter #(= :paid (:status %)))
     (map :amount)
     (reduce + 0))
```

### `some->` and `as->`
- `some->` short-circuits and returns `nil` if any step returns `nil` (like optional chaining `?.` in JS/TS).
- `as->` binds the intermediate value to a name when argument positions vary across steps:
  ```clojure
  (as-> [1 2 3] v
    (map inc v)
    (nth v 1))
  ;; => 3
  ```

---

## 5. Building Functions from Functions

Instead of writing `(fn [x] ...)` every time, combine existing functions directly:

- **`partial`**: Pre-fills leading arguments:
  ```clojure
  (def add-tax (partial * 1.08))
  (add-tax 100) ;; => 108.0
  ```
- **`comp`**: Composes functions right-to-left:
  ```clojure
  (def clean-name (comp clojure.string/lower-case clojure.string/trim))
  (clean-name "  ADA  ") ;; => "ada"
  ```
- **`complement`**: Negates a predicate:
  ```clojure
  (def not-empty? (complement empty?))
  ```
- **`juxt`**: Applies multiple functions to the same input and returns a vector of results:
  ```clojure
  ((juxt :min :max) {:min 2 :max 9}) ;; => [2 9]
  ((juxt count first last) [10 20 30]) ;; => [3 10 30]
  ```

---

## 6. Exercises

Open [`src/ufp/lesson04.clj`](../src/ufp/lesson04.clj) and implement:

1. `paid-revenue`: Sum `:amount` of orders whose `:status` is `:paid` using `->>`.
2. `active-user-emails`: Extract lowercased `:email` strings for `:active` users (skipping missing emails with `keep`).
3. `index-by`: Re-implement indexing a collection of maps by a key function `f` using `reduce`.
4. `word-lengths`: Given a sentence string, split on whitespace and return a map of `{word length}` using `reduce` or `into`.

Run the tests with:
```bash
clj -M:test -e "(require 'ufp.lesson04-test) (clojure.test/run-tests 'ufp.lesson04-test)"
```
