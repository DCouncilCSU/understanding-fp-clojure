

### AI Generated Tutorial
#### I made this with Gemini 4 Hydrogen
"Create an Understanding Functional Programming tutorial, based on the Clojure language. It should be a series of lessons that teach someone with existing programming knowledge about the Clojure language syntax as well as fundamentals of functional programming. Maybe the course can be a git repository, with a markdown for each lesson and some guidelines.""

# Understanding Functional Programming (with Clojure)

A hands-on, concept-first course for programmers who already know at least one imperative or object-oriented language (Python, JavaScript/TypeScript, Java, Go, C#, etc.) and want to **think functionally**—using Clojure as the vehicle.

Clojure has almost no syntax to memorize, treats immutable data as the default, and separates *values*, *identities*, and *side effects* cleanly. That makes it an ideal language for learning functional programming without drowning in type-theory jargon.

---

## Course Structure

Work through the lessons in order. Each lesson pairs **functional programming concepts** with **Clojure syntax and idioms**, includes side-by-side comparisons to imperative code, and ends with exercises you can run and test locally.

| # | Lesson | Core FP Concepts | Clojure Topics | Exercises |
|---|--------|------------------|----------------|-----------|
| 01 | [S-Expressions, Values, and the REPL](lessons/01-syntax-and-repl.md) | Expressions vs. statements, referential values | Prefix notation, literals, `def`, `let`, `if`, `cond`, truthiness | [`ufp.lesson01`](src/ufp/lesson01.clj) |
| 02 | [Pure Functions, Immutability, and Structural Sharing](lessons/02-purity-and-immutability.md) | Purity, referential transparency, persistent data | `defn`, multi-arity, variadic fns, `fn`, `#()`, closures | [`ufp.lesson02`](src/ufp/lesson02.clj) |
| 03 | [Immutable Data Structures as First-Class Citizens](lessons/03-data-structures.md) | Data-oriented modeling, persistent collections | Lists, vectors, maps, sets, `assoc`/`update`, destructuring | [`ufp.lesson03`](src/ufp/lesson03.clj) |
| 04 | [Higher-Order Functions and Sequence Pipelines](lessons/04-higher-order-functions.md) | Transforming data vs. mutating loops, composition | `seq` abstraction, `map`, `filter`, `reduce`, `->`, `->>`, `comp` | [`ufp.lesson04`](src/ufp/lesson04.clj) |
| 05 | [Recursion, Tail Calls, and Lazy Sequences](lessons/05-recursion-and-laziness.md) | Structural recursion, tail-call optimization, laziness | `loop`/`recur`, `lazy-seq`, infinite seqs, `doall`/`doseq` | [`ufp.lesson05`](src/ufp/lesson05.clj) |
| 06 | [State, Identity, and Managed Mutation](lessons/06-state-and-identity.md) | Epochal time model, functional core / imperative shell | `atom`, `swap!`, `reset!`, `ref`/`dosync`, `agent`, `volatile!` | [`ufp.lesson06`](src/ufp/lesson06.clj) |
| 07 | [Polymorphism Without Classes](lessons/07-polymorphism-and-abstractions.md) | Expression problem, open dispatch, separating data & behavior | `defmulti`/`defmethod`, `defprotocol`, `defrecord`, `ns` | [`ufp.lesson07`](src/ufp/lesson07.clj) |
| 08 | [Real-World Functional Design (Capstone)](lessons/08-functional-design-capstone.md) | Functional architecture, data-as-errors, transducers preview | Pure ledger/order pipeline, `ex-info`, `clojure.test`, `eduction` | [`ufp.lesson08`](src/ufp/lesson08.clj) |

---

## Prerequisites & Setup

Before starting, read [GUIDELINES.md](GUIDELINES.md) for how to approach the REPL, read parentheses effortlessly, and work through exercises.

### 1. Install Java and the Clojure CLI

Clojure runs on the JVM (Java 17+ recommended):

- **macOS (Homebrew):**
  ```bash
  brew install openjdk
  brew install clojure/tools/clojure
  ```
  You probably need to symlink this jdk to the MacOS java install... something like
  ```
  sudo ln -sfn /opt/homebrew/opt/openjdk/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk.jdk
  ```
- **Linux / Windows (WSL2):** Follow the official [Clojure Getting Started](https://clojure.org/guides/install_clojure) guide.
- **Lightweight alternative:** [Babashka](https://babashka.org/) (`bb`) starts in milliseconds and can run almost all pure Clojure snippets in lessons 01–05 and 08.

### 2. Verify Your Setup

From the repository root:

```bash
# Start an interactive REPL
clj
```

Inside the REPL, try:

```clojure
(+ 1 2 3)
;; => 6
```

### 3. Run the Test Suite

Starter exercise files live in `src/ufp/`, unit tests in `test/ufp/`, and reference solutions in `solutions/ufp/`.

```bash
# Run all tests against your implementations in src/ufp/
clj -M:test-all

# Run a single lesson's tests from the REPL
clj -M:test -e "(require 'ufp.lesson01-test) (clojure.test/run-tests 'ufp.lesson01-test)"
```

To run the test suite against the reference solutions (ignoring `src/`):

```bash
clj -M:solutions-test
```

### 4. Editor Support (Recommended)

Interactive REPL evaluation inside your editor is the single biggest productivity boost in Clojure:

- **VS Code:** [Calva](https://calva.io/)
- **Neovim:** [Conjure](https://github.com/Olical/conjure)
- **Emacs:** [CIDER](https://docs.cider.mx/)
- **IntelliJ IDEA:** [Cursive](https://cursive-ide.com/)

---

## Repository Layout

```text
understanding-fp-clojure/
├── README.md          # Course overview, setup, and syllabus
├── GUIDELINES.md      # Study habits, REPL workflow, and Clojure style rules
├── deps.edn           # Clojure CLI dependencies and :test / :solutions-test aliases
├── lessons/           # 8 progressive markdown lessons
├── src/ufp/           # Exercise starter namespaces (implement your solutions here)
├── test/ufp/          # clojure.test suites for every lesson
└── solutions/ufp/     # Reference solutions with idiomatic explanations
```
