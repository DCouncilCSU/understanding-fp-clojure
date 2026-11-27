# Course & Style Guidelines

These guidelines explain **how to study this course effectively** and the **coding conventions** used across the lessons, exercises, and solutions.

---

## 1. Study Guidelines: How to Learn FP in Clojure

### Work Inside the REPL, Not Just the Terminal
In many languages, the edit–compile–run cycle takes seconds or minutes. In Clojure, you keep a long-running REPL alive and evaluate individual expressions directly from your editor:

1. Open `src/ufp/lesson01.clj`.
2. Load the namespace in your REPL (`(require 'ufp.lesson01 :reload)` or via your editor's "Load file" shortcut).
3. Put experiments inside `(comment ...)` blocks at the bottom of the file and evaluate them one form at a time.
4. Once an expression behaves as expected, move it into a `defn` and re-run the tests.

### How to Read Parentheses Without Counting Them
Newcomers often try to match every `(` and `)` visually. Instead:

- **Read indentation, not parens.** Properly indented Clojure tells you the nesting structure at a glance, just like Python.
- **Let your editor manage delimiters.** Enable structural editing (Paredit / Parinfer / Smartparens in Calva or CIDER) and rainbow delimiters.
- **Read from inside out—or top to bottom with threading.** `(f (g (h x)))` applies `h`, then `g`, then `f`. The same pipeline written with `(-> x h g f)` reads top-to-bottom.

### Break Imperative Habits Deliberately
When solving exercises, watch for these reflexes from imperative/OO languages:

| Imperative Reflex | Functional Clojure Habit |
|---|---|
| `total = 0; for x in xs: total += x` | `(reduce + 0 xs)` |
| Mutating an object field in place | Returning a new map with `(assoc m :k v)` or `(update m :k f)` |
| Early `return` inside nested `if`s | Expression-oriented `cond`, `if`, or `when` returning a value |
| Throwing exceptions for expected validation errors | Returning data (`{:ok value}` or `{:error reason}`) |
| Building a `User` class with getters/setters | Plain map `{:user/id 1 :user/name "Ada"}` + pure functions |

### Use Git to Track Your Progress
This repository is a Git repo so you can checkpoint your work cleanly:

```bash
# Create a personal branch before editing exercises
git checkout -b my-progress

# Commit after finishing each lesson
git add src/ufp/lesson01.clj
git commit -m "Complete lesson 01 exercises"
```

---

## 2. Clojure Code Style Guidelines

The lessons and reference solutions follow standard community conventions (based on the [Clojure Style Guide](https://guide.clojure.style/)):

### Formatting & Delimiters
- **2-space indentation** for body forms; align function arguments vertically when wrapping across lines.
- **No dangling closing parentheses** on their own lines. Stack closing delimiters at the end of the last expression:
  ```clojure
  ;; Good
  (defn greet [name]
    (str "Hello, " name "!"))

  ;; Avoid
  (defn greet [name]
    (str "Hello, " name "!")
  )
  ```
- **Spaces, not commas**, separate elements in collections (Clojure treats commas as whitespace):
  - Prefer `[1 2 3]` and `{:a 1 :b 2}` over `[1, 2, 3]`.

### Naming Conventions
- **`kebab-case`** for functions, vars, and keywords: `calculate-total`, `:line-items`.
- **`PascalCase`** for protocols, records, and Java interop types: `PaymentProcessor`, `OrderRecord`.
- **`?` suffix** for predicates (functions returning a boolean/truthy value): `valid-order?`, `empty?`.
- **`!` suffix** for functions that mutate state or perform intentional side effects: `swap!`, `reset!`, `save-report!`.
- **`*earmuffs*`** for dynamic vars: `*out*`, `*config*`.

### Idiomatic Patterns
- **Prefer pure functions by default.** Keep I/O (`println`, file reads, HTTP, database calls) at the edges of your program.
- **Prefer `when` over single-branch `if`.** Use `(when cond body)` when there is no `else` branch; use `(if cond then else)` only when both branches exist.
- **Prefer `seq` for emptiness checks.** `(seq xs)` returns `nil` when `xs` is empty and a truthy sequence otherwise. Use `(empty? xs)` only when a strict boolean is needed, and `(seq xs)` for non-empty checks.
- **Use keywords as functions for map lookups.** Prefer `(:email user)` over `(get user :email)` when the key is a literal keyword and the map might be `nil`.
- **Keep `(comment ...)` blocks as Rich Comment Blocks.** Put runnable scratch expressions inside `(comment ...)` at the bottom of namespaces rather than leaving top-level side effects that execute when a file is loaded.

### Documentation & Docstrings
- Place docstrings **before** the parameter vector in `defn`:
  ```clojure
  (defn apply-discount
    "Returns price reduced by rate (e.g. 0.15 for 15% off)."
    [price rate]
    (* price (- 1 rate)))
  ```
- Add inline comments to explain **why** (invariants, edge cases, performance tradeoffs), not **what** obvious expressions do.

---

## 3. Exercise Workflow Rules

1. Read the lesson markdown completely, trying the snippets in your REPL as you go.
2. Open the matching `src/ufp/lessonXX.clj` file and replace each `;; TODO` with your implementation.
3. Run the lesson's tests frequently—aim for small, incremental steps.
4. Only read `solutions/ufp/lessonXX.clj` after your tests pass (to compare idioms) or if you are genuinely stuck after trying hints.
5. Refactor! Once tests pass, ask: *Can I replace explicit recursion with `map`/`filter`/`reduce`? Can a nested call become a `->` or `->>` pipeline?*
