# Lesson 01: S-Expressions, Values, and the REPL

> **FP Focus:** Expressions over statements; evaluating to values rather than mutating variables.  
> **Clojure Focus:** Prefix notation, S-expressions, literals, `def`, `let`, `if`, `when`, `cond`, truthiness.  
> **Exercises:** [`src/ufp/lesson01.clj`](../src/ufp/lesson01.clj) | **Tests:** [`test/ufp/lesson01_test.clj`](../test/ufp/lesson01_test.clj)

---

## 1. Why Does Clojure Look Like That?

Coming from Python, JavaScript, Java, or Go, the first thing you notice in Clojure is the parentheses:

```clojure
(+ 1 2 3)
;; => 6
```

In most languages, syntax has dozens of special rules: infix operators (`1 + 2 * 3`), operator precedence tables, `if (...) { ... } else { ... }`, `for (...)`, method calls `obj.method(a, b)`, and statements vs. expressions.

Clojure replaces almost all of that with **one uniform rule** called an **S-expression** (symbolic expression):

```clojure
(operator arg1 arg2 arg3 ...)
```

The first item inside `(...)` is what to do (a function, macro, or special form), and everything after it is an argument.

### Three Big Wins of Prefix Notation

1. **No operator precedence bugs or memorization.**
   In Python/JS, `1 + 2 * 3` is `7`, while `(1 + 2) * 3` is `9`. In Clojure, structure is always explicit:
   ```clojure
   (+ 1 (* 2 3))   ;; => 7
   (* (+ 1 2) 3)   ;; => 9
   ```
2. **Arbitrary arity comes free.**
   Operators like `+`, `*`, `<`, and `=` accept as many arguments as you want:
   ```clojure
   (+ 1 2 3 4 5)   ;; => 15
   (< 1 3 5 9)     ;; => true (monotonically increasing!)
   (= 4 4 4)       ;; => true
   ```
3. **Code is data (homoiconicity).**
   The expression `(+ 1 2)` is literally a Clojure list containing the symbol `+`, `1`, and `2`. Because code is written using Clojure's own data structures, Clojure macros can inspect and transform code using the same functions you use on lists and maps.

---

## 2. Expressions vs. Statements

In imperative languages, many constructs are **statements** that perform an action and produce no value:

```python
# Python: `if` statement mutates a variable
if score >= 90:
    grade = "A"
else:
    grade = "B"
```

In functional programming, **everything is an expression**—every form evaluates to a value:

```clojure
;; Clojure: `if` evaluates to a value directly
(def grade
  (if (>= score 90)
    "A"
    "B"))
```

Because `if` returns a value, you don't need an uninitialized `grade` variable or mutation!

---

## 3. Core Scalar Values & Literals

Clojure evaluates literals to themselves:

| Type | Examples | Notes |
|---|---|---|
| Longs & BigInts | `42`, `-7`, `100N` | Arbitrary precision with `N` suffix |
| Doubles | `3.14`, `-0.5` | Standard 64-bit IEEE floats |
| Ratios | `1/3`, `22/7` | Exact rational numbers! `(+ 1/3 1/6)` => `1/2` |
| Strings | `"hello"` | Double quotes only (always immutable JVM `String`) |
| Characters | `\a`, `\newline`, `\space` | Single character literal |
| Booleans | `true`, `false` | Standard booleans |
| Null | `nil` | Absence of a value (like `None` / `null`) |
| Keywords | `:name`, `:status/ok` | Symbolic identifiers that evaluate to themselves |
| Symbols | `x`, `map`, `clojure.string/join` | Names that look up values |

### What Are Keywords?
Keywords (`:id`, `:email`, `:error`) are lightweight interned identifiers, similar to Symbols in Ruby/JS or enum tags, except you never have to declare them upfront. They have fast equality checks and are heavily used as map keys and status tags.

---

## 4. Naming Values: `def` vs. `let`

### Top-Level Bindings with `def`
`def` binds a name in the current namespace:

```clojure
(def tax-rate 0.08)
(def subtotal 50.0)

(* subtotal (+ 1 tax-rate))
;; => 54.0
```

> **Important:** Treat `def` as defining module-level constants or functions—never use `def` inside functions to simulate mutable local variables!

### Local Scoped Bindings with `let`
Inside expressions, use `let` to create **immutable, lexically scoped** local bindings:

```clojure
(let [price 25.0
      qty   3
      total (* price qty)]
  (str "Total: $" total))
;; => "Total: $75.0"
```

Notice two crucial properties of `let`:
1. Bindings come in pairs inside a vector `[name1 val1 name2 val2 ...]`.
2. Later bindings can reference earlier ones (`total` uses `price` and `qty`).
3. Outside the closing `)` of `let`, `price`, `qty`, and `total` do not exist.

Wait: can you "reassign" a `let` binding? No—you can only shadow it inside a nested scope, leaving the outer binding untouched:

```clojure
(let [x 10]
  (let [x 20]
    x)   ;; => 20 inside inner scope
  x)     ;; => 10 in outer scope!
```

---

## 5. Control Flow & Truthiness

### Truthiness: Simple and Consistent
In Python and JavaScript, truthiness has edge cases (`0`, `""`, `[]`, `{}` are all falsy).
In Clojure, **only two values are falsy: `nil` and `false`**. Everything else—including `0`, `""`, `[]`, and `{}`—is truthy!

```clojure
(if 0 "truthy" "falsy")    ;; => "truthy"
(if "" "truthy" "falsy")   ;; => "truthy"
(if [] "truthy" "falsy")   ;; => "truthy"
(if nil "truthy" "falsy")  ;; => "falsy"
```

*(To check if a collection has items, use `(seq coll)`, which returns `nil` when empty—we'll cover this in Lesson 03.)*

### `if`, `when`, and `cond`

- **`if`**: `(if test then-expr else-expr)` — always takes a condition and up to two expressions (if `else-expr` is omitted and test is falsy, returns `nil`).
- **`when`**: `(when test expr1 expr2 ...)` — use when you only care about the truthy branch (and optionally want multiple expressions; it wraps an implicit `do`).
- **`cond`**: multi-branch conditional, like `if / elif / else`:

```clojure
(let [temp 72]
  (cond
    (< temp 32) "freezing"
    (< temp 60) "chilly"
    (< temp 80) "pleasant"
    :else       "hot"))
;; => "pleasant"
```

Why does `:else` work as the default branch? Because `:else` is a keyword, and every keyword is truthy!

### `do` for Sequencing Side Effects
When you need to evaluate multiple expressions in sequence (e.g., logging before returning a value), wrap them in `do`. It evaluates all forms in order and returns the value of the **last** one:

```clojure
(do
  (println "Computing...")
  (+ 2 3))
;; prints: Computing...
;; => 5
```

---

## 6. Mental Model Check: Imperative vs. Clojure

Compare calculating a shipping fee:

```javascript
// JavaScript
function shippingFee(orderTotal, isMember) {
  if (isMember || orderTotal >= 50) {
    return 0;
  } else if (orderTotal >= 20) {
    return 4.99;
  } else {
    return 7.99;
  }
}
```

```clojure
;; Clojure
(cond
  (or is-member (>= order-total 50)) 0
  (>= order-total 20)                4.99
  :else                              7.99)
```

Notice `or` and `and` are short-circuiting macros that return the deciding **value**, not necessarily a boolean:
- `(or nil false "fallback")` => `"fallback"`
- `(and true 42)` => `42`

---

## 7. Exercises

Open [`src/ufp/lesson01.clj`](../src/ufp/lesson01.clj) and implement:

1. `circle-area`: Compute area $\pi r^2$ using `let` and `Math/PI`.
2. `classify-temperature`: Use `cond` to return `:freezing`, `:cold`, `:mild`, or `:hot`.
3. `safe-divide`: Return `(/ a b)` when `b` is non-zero, or `nil` when `b` is zero (avoiding division by zero).
4. `shipping-cost`: Compute shipping cost with `let` and `cond` based on subtotal and membership flag.

Run the tests with:
```bash
clj -M:test -e "(require 'ufp.lesson01-test) (clojure.test/run-tests 'ufp.lesson01-test)"
```
