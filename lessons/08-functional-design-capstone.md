# Lesson 08: Real-World Functional Design (Capstone)

> **FP Focus:** Combining pure domain modeling, data-as-errors, event-sourced state transitions, and composable pipelines into a complete system.  
> **Clojure Focus:** Pure core + thin `atom` shell, `ex-info`, `clojure.test`, transducers preview (`comp`, `map`, `filter`, `transduce`).  
> **Exercises:** [`src/ufp/lesson08.clj`](../src/ufp/lesson08.clj) | **Tests:** [`test/ufp/lesson08_test.clj`](../test/ufp/lesson08_test.clj)

---

## 1. Putting Every Lesson Together

Across Lessons 01–07, you learned the core building blocks of functional programming in Clojure:
- **Values & Expressions** (Lesson 01)
- **Pure Functions & Closures** (Lesson 02)
- **Immutable Data Modeling & Destructuring** (Lesson 03)
- **Sequence Pipelines & Composition** (Lesson 04)
- **Tail Recursion & Laziness** (Lesson 05)
- **Managed State via Functional Core / Imperative Shell** (Lesson 06)
- **Open Polymorphism via Multimethods & Protocols** (Lesson 07)

Now let's combine them to design a clean, real-world module: **an immutable expense & budget ledger**.

---

## 2. Modeling Errors as Data (Not Exceptions)

In imperative code, validation errors often throw exceptions for normal business cases (`throw new InsufficientFundsException(...)`), which breaks control flow and forces `try/catch` everywhere.

In functional code, expected validation failures are **ordinary return values**—for example, tagged maps:

```clojure
;; Success
{:ok? true  :value new-ledger}

;; Failure
{:ok? false :error :negative-amount :details {:amount -10}}
```

*(When an unexpected bug or boundary error occurs and you DO want an exception, Clojure's `(ex-info "Message" {:context 123})` attaches structured data right onto the exception, readable via `(ex-data e)`.)*

### Threading Fallible Steps Cleanly
When multiple pure validation steps run in sequence, a tiny helper avoids nested `if`s:

```clojure
(defn bind-result
  "If res is :ok?, applies f to (:value res); otherwise short-circuits."
  [res f]
  (if (:ok? res)
    (f (:value res))
    res))
```

Look familiar? That's the core idea behind the **Result / Either** pattern in functional languages—expressed in 4 lines of plain Clojure!

---

## 3. Event-Sourced State Transitions

Instead of mutating a ledger in place, model every change as a pure **reducer step**:

```clojure
(defn apply-entry [ledger entry]
  ;; Pure: takes old ledger value + new entry value -> returns new ledger value
  ...)
```

Then rebuilding the current ledger from an entire history log is literally one line:

```clojure
(reduce apply-entry initial-ledger entries)
```

Notice what you get **for free** with this design:
- **Time travel / auditability:** Every state is just a fold over immutable events.
- **Deterministic testing:** Pass a vector of sample events to `reduce` and assert the final map.
- **Easy persistence & concurrency:** Wrap `initial-ledger` in an `atom` in your thin imperative shell (`(swap! ledger-atom apply-entry entry)`).

---

## 4. Transducers Preview: Composable Pipelines Without Intermediate Sequences

Earlier, we wrote pipelines with `->>`:

```clojure
(->> transactions
     (filter #(= :expense (:type %)))
     (map :amount)
     (reduce + 0))
```

Notice that `filter` and `map` normally allocate intermediate lazy sequences at each step. When you omit the collection argument from `filter` or `map`, Clojure returns a **transducer** (a composable transformation recipe):

```clojure
(def expense-total-xf
  (comp
    (filter #(= :expense (:type %)))
    (map :amount)))

(transduce expense-total-xf + 0 transactions)
```

Transducers decouple **what transformation to perform** from **the container or context** (`transduce`, `into`, `sequence`, or even async `core.async` channels)—with zero intermediate sequence allocations!

---

## 5. Capstone Exercises

Open [`src/ufp/lesson08.clj`](../src/ufp/lesson08.clj) and build a complete **Expense Ledger** module:

1. `validate-entry`: Pure validator returning `{:ok? true :value normalized-entry}` or `{:ok? false :error ...}` (must have non-empty `:category` keyword/string, positive `:amount`, and `:type` in `#{:income :expense}`).
2. `apply-entry`: Pure state transition updating `{:balance ..., :entries [...], :by-category {...}}`.
3. `process-entry`: Combines `validate-entry` and `apply-entry` returning a tagged result map (`:ok?`).
4. `category-summary`: Given a sequence of entries, summarize total `:expense` amounts by `:category` (bonus: try using `transduce` or `->>`).
5. `create-ledger-service`: Imperative shell returning an `atom`-backed map/closures `{:state state-atom :submit! fn}` that validates and applies entries safely.

Run the **entire course test suite** with:
```bash
clj -M:test
```

---

## 6. Where to Go Next

Congratulations on completing the course! To deepen your Clojure and FP skills:
- **Practice problems:** [4Clojure / 4Ever-Clojure](https://4clojure.oxal.org/) and [Exercism Clojure Track](https://exercism.org/tracks/clojure)
- **Books:** *Clojure for the Brave and True* (Daniel Higginbotham), *Getting Clojure* (Russ Olsen), *Elements of Clojure* (Zach Tellman)
- **Talks:** Rich Hickey's *"Simple Made Easy"* and *"The Value of Values"*
- **Ecosystem:** `clojure.spec.alpha` / `Malli` (data schemas), `core.async` (CSP concurrency), `Babashka` (fast Clojure scripting)
