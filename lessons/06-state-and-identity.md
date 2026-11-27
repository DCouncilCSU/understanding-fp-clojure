# Lesson 06: State, Identity, and Managed Mutation

> **FP Focus:** Rich Hickey's Epochal Time Model; separating Value, Identity, and State; Functional Core / Imperative Shell.  
> **Clojure Focus:** `atom`, `@` (`deref`), `swap!`, `reset!`, `add-watch`, and a brief look at `ref`, `agent`, and `volatile!`.  
> **Exercises:** [`src/ufp/lesson06.clj`](../src/ufp/lesson06.clj) | **Tests:** [`test/ufp/lesson06_test.clj`](../test/ufp/lesson06_test.clj)

---

## 1. If Everything Is Immutable, How Do Programs Have State?

Real applications have caches, counters, active user sessions, and databases—things that clearly change over time. How does functional programming reconcile **immutability** with **state**?

In object-oriented programming, **state and identity are fused together**: a `BankAccount` object mutates its `balance` field in place. If another thread reads it mid-update, you need locks everywhere.

Clojure separates three distinct concepts (Rich Hickey's **Epochal Time Model**):

1. **Value:** An immutable fact, like `100` or `{:balance 100}`. Values never change.
2. **Identity:** A logical entity that takes on a sequence of values over time (e.g., *"Alice's account"*).
3. **State:** The value of an identity at a specific point in time.

Think of a Git branch:
- Each **commit** is an immutable **value**.
- The **branch name** (`main`) is an **identity** that moves forward from one commit to the next.
- Anyone inspecting an older commit always sees a consistent snapshot—reads never block writes!

---

## 2. `atom`: Managed Synchronous State

An **atom** is Clojure's workhorse reference type for managing independent, synchronous, thread-safe state.

### Creating and Reading an Atom
```clojure
(def counter (atom 0))

;; Dereference (read) the current value with @ or `deref`
@counter        ;; => 0
(deref counter) ;; => 0
```

Notice `@counter` always gives you a **plain immutable value**. Once you read it, no other thread can mutate the value you hold!

### Updating an Atom Safely with `swap!` and `reset!`

- **`swap!`**: `(swap! a f & args)` applies a pure function `f` to the current value to compute the next value:
  ```clojure
  (swap! counter inc)     ;; => 1
  (swap! counter + 10)    ;; => 11
  ```
- **`reset!`**: `(reset! a new-val)` unconditionally sets the atom to `new-val`:
  ```clojure
  (reset! counter 0)      ;; => 0
  ```

### Why `swap!` Requires a Pure Update Function
Under the hood, `swap!` uses hardware **Compare-And-Swap (CAS)**—an optimistic lock-free loop:
1. Read current value `v`.
2. Compute `new-v = (f v)`.
3. Atomically set the atom to `new-v` *only if* it is still `v`.
4. If another thread changed the atom in the meantime, **retry from step 1!**

Because step 2 may run multiple times under contention, **`f` passed to `swap!` MUST be pure and side-effect-free** (no `println`, no HTTP calls, no mutating external things).

---

## 3. Functional Core, Imperative Shell

The cleanest architecture for Clojure (and any FP system) splits your code into two layers:

1. **Functional Core (90% of your code):** Pure functions taking immutable data and returning new immutable data.
   ```clojure
   ;; Pure state transition: (state, event) -> new-state
   (defn deposit [account amount]
     (if (pos? amount)
       (update account :balance + amount)
       account))
   ```
2. **Imperative Shell (thin outer layer):** Holds the `atom` (or talks to a DB/HTTP), calls the pure core inside `swap!`, and performs I/O.
   ```clojure
   (def account-state (atom {:owner "Ada" :balance 100}))

   (defn deposit! [amount]
     (swap! account-state deposit amount))
   ```

Why is this so effective? You can test `deposit` exhaustively with zero atoms, zero mocks, and zero concurrency setup!

---

## 4. Watching State Changes and Validators

Atoms support built-in hooks for observability and invariants:

```clojure
;; Validator: reject invalid transitions with an exception
(def positive-balance
  (atom 50 :validator #(>= % 0)))

;; (swap! positive-balance - 100) ;; throws IllegalStateException!

;; Watcher: react *after* a transition succeeds
(add-watch counter :logger
  (fn [key ref old-val new-val]
    (println "Changed from" old-val "to" new-val)))
```

---

## 5. Other Reference Types (When `atom` Isn't Enough)

You'll use `atom` 95% of the time, but Clojure offers specialized tools for specific concurrency patterns:

| Type | Coordination | Timing | Use Case |
|---|---|---|---|
| `atom` | Independent | Synchronous | Single cache, app state, counters |
| `ref` | Coordinated (`dosync`, `alter`) | Synchronous (STM) | Atomic multi-account transfers (Software Transactional Memory) |
| `agent` | Independent (`send`, `send-off`) | Asynchronous | Background logging, serialized async worker queue |
| `volatile!` | Unsynchronized | Synchronous | High-performance local mutable state inside transducers |

---

## 6. Exercises

Open [`src/ufp/lesson06.clj`](../src/ufp/lesson06.clj) and implement:

1. `create-store`: Return a new atom initialized with `{}` (or an initial map).
2. `put-item!`: Store `k -> v` in the store atom using `swap!` and `assoc`.
3. `record-visit!`: Increment a visitor count for `page` in a stats atom (handling missing keys gracefully).
4. `pop-task!`: Atomically remove and return the first task from a queue atom using `swap-vals!` (which returns `[old-val new-val]`).

Run the tests with:
```bash
clj -M:test -e "(require 'ufp.lesson06-test) (clojure.test/run-tests 'ufp.lesson06-test)"
```
