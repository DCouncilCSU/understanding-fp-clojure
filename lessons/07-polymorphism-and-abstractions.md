# Lesson 07: Polymorphism Without Classes

> **FP Focus:** Solving the Expression Problem; open dispatch; decoupling data shapes from polymorphic behavior.  
> **Clojure Focus:** `defmulti`/`defmethod`, `defprotocol`, `defrecord`, `extend-type`, `reify`, namespaces (`ns`).  
> **Exercises:** [`src/ufp/lesson07.clj`](../src/ufp/lesson07.clj) | **Tests:** [`test/ufp/lesson07_test.clj`](../test/ufp/lesson07_test.clj)

---

## 1. Polymorphism Without Inheritance Hierarchies

In class-based OO languages, polymorphism usually means **single dispatch on the receiver's class**: `shape.area()` looks up the class of `shape` and calls its `area` method.

That comes with two painful limitations:
1. You can only dispatch on the single type of `this`, not on arbitrary values or combinations of arguments.
2. Adding a new method to an existing third-party class (like `String` or `java.time.Instant`) requires wrapper classes or monkey-patching.

Clojure gives you **two distinct polymorphism tools**—and neither forces you into inheritance trees!

---

## 2. Multimethods (`defmulti` / `defmethod`): Dispatch on Anything

A **multimethod** splits polymorphism into two parts:
1. `defmulti`: A **dispatch function** that inspects the arguments and returns a dispatch value.
2. `defmethod`: Implementations registered for each dispatch value (plus `:default`).

```clojure
;; Dispatch on the :kind key of the map
(defmulti area :kind)

(defmethod area :circle [{:keys [radius]}]
  (* Math/PI radius radius))

(defmethod area :rectangle [{:keys [width height]}]
  (* width height))

(defmethod area :default [shape]
  (throw (ex-info "Unknown shape" {:shape shape})))

(area {:kind :circle :radius 2})          ;; => 12.566370614359172
(area {:kind :rectangle :width 3 :height 4}) ;; => 12
```

### Multi-Argument Dispatch
Because the dispatch function can compute *anything* from *all* arguments, you can dispatch on two values at once:

```clojure
(defmulti collide (fn [a b] [(:type a) (:type b)]))

(defmethod collide [:asteroid :ship] [a b] :damage-ship)
(defmethod collide [:laser :asteroid] [a b] :destroy-asteroid)
```

**When to use multimethods:** When dispatch logic depends on data values, multiple arguments, or open extensibility across namespaces.

---

## 3. Protocols & Records: Fast, Interface-Based Dispatch

When you want **fast single-type polymorphism** (compiled directly to JVM interfaces) without coupling behavior to class definitions, use **`defprotocol`**.

```clojure
(defprotocol Serializable
  "Converts values into a portable string representation."
  (serialize [this]))

;; Extend existing types WITHOUT modifying their source code!
(extend-protocol Serializable
  String
  (serialize [s] (pr-str s))

  Long
  (serialize [n] (str n))

  clojure.lang.IPersistentMap
  (serialize [m] (pr-str m)))

(serialize 42)        ;; => "42"
(serialize {:a 1})    ;; => "{:a 1}"
```

Notice what just happened: we added a new operation `serialize` to Java's built-in `String` and `Long` classes *without* subclassing, wrappers, or monkey-patching—and **only in namespaces that choose to see `Serializable`**.

### `defrecord`: Domain Maps with Concrete Types
When you want both a named type (for fast protocol dispatch) and full Clojure map behavior (`:key` lookup, `assoc`, destructuring), use `defrecord`:

```clojure
(defrecord Circle [radius]
  Serializable
  (serialize [_] (str "circle:" radius)))

(def c (->Circle 5))
(:radius c)      ;; => 5 (works just like a map!)
(serialize c)    ;; => "circle:5"
```

*(Need an anonymous one-off object implementing a protocol without naming a record? Use `(reify ProtocolName (method [this ...] ...))`.)*

---

## 4. Organizing Modules with `ns`

As programs grow, organize pure domains into **namespaces** using `ns`:

```clojure
(ns my-app.billing
  (:require [clojure.string :as str]
            [my-app.pricing :refer [apply-discount]]))
```

- **`:as alias`** (preferred): Keeps origins explicit (`str/trim`, `str/upper-case`).
- **`:refer [sym]`**: Imports specific symbols directly into the namespace. Avoid `:refer :all` so readers always know where functions come from.

---

## 5. Exercises

Open [`src/ufp/lesson07.clj`](../src/ufp/lesson07.clj) and implement:

1. `format-event` (multimethod): Dispatch on `:type` for `:click`, `:purchase`, and `:default`.
2. `Describable` (protocol) + `describe`: Extend `String`, `Long`, and `clojure.lang.PersistentVector` (or `clojure.lang.IPersistentVector`).
3. `UserRecord` (`defrecord`): Implement `Describable` on a `UserRecord` `[username role]`.
4. `route-request` (multimethod): Dispatch on `[(:method req) (:path req)]` for HTTP-like request maps.

Run the tests with:
```bash
clj -M:test -e "(require 'ufp.lesson07-test) (clojure.test/run-tests 'ufp.lesson07-test)"
```
