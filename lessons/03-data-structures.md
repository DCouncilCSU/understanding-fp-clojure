# Lesson 03: Immutable Data Structures as First-Class Citizens

> **FP Focus:** Data-oriented programming; modeling domains with plain immutable collections instead of classes.  
> **Clojure Focus:** Lists, vectors, maps, sets, `conj`, `get`, `assoc`, `dissoc`, `update`, `-in` functions, destructuring.  
> **Exercises:** [`src/ufp/lesson03.clj`](../src/ufp/lesson03.clj) | **Tests:** [`test/ufp/lesson03_test.clj`](../test/ufp/lesson03_test.clj)

---

## 1. The Four Core Collection Types

In object-oriented languages, you invent a new `class` for every domain concept (`User`, `Order`, `LineItem`), each hiding data behind custom methods.

In Clojure, you follow Alan Perlis's famous maxim:
> *"It is better to have 100 functions operate on one data structure than 10 functions on 10 data structures."*

Clojure gives you four rich, immutable, value-equal data structures out of the box:

| Collection | Literal Syntax | Ordered? | Key Feature |
|---|---|---|---|
| **List** | `'(1 2 3)` | Yes (sequential) | Singly-linked; fast prepend (`conj` adds at **front**); used for code |
| **Vector** | `[1 2 3]` | Yes (indexed) | Fast random access `(nth v i)`, fast append (`conj` adds at **end**) |
| **Map** | `{:a 1 :b 2}` | Unordered* | Key-value lookup in ~O(1) (`hash-map`); keys can be anything |
| **Set** | `#{:a :b :c}` | Unordered* | Unique elements, fast membership check (`contains?`) |

*\*`sorted-map` and `sorted-set` exist when you need key ordering.*

### Value Equality by Default
Two collections with the same contents are always equal with `=`—no `.equals()` or `hashCode()` boilerplate needed:

```clojure
(= {:a 1 :b [2 3]} {:b [2 3] :a 1})
;; => true
```

---

## 2. Essential Collection Operations

Every operation returns a **new** collection while leaving the original untouched.

### `conj` (Conjoin) — Add in the Collection's Natural Position
```clojure
(conj [1 2] 3)     ;; => [1 2 3]     (vectors append at the end)
(conj '(1 2) 3)    ;; => (3 1 2)     (lists prepend at the front)
(conj #{1 2} 3)    ;; => #{1 3 2}    (sets add anywhere)
(conj {:a 1} [:b 2]) ;; => {:a 1, :b 2}
```

### Working with Maps
```clojure
(def user {:id 1 :name "Ada" :role :member})

;; Reading
(get user :name)              ;; => "Ada"
(get user :nickname "anon")   ;; => "anon" (default when missing)
(:name user)                  ;; => "Ada"  (keyword as function! Nil-safe!)
(user :role)                  ;; => :member (map as function!)

;; "Modifying" (returns a new map)
(assoc user :role :admin)     ;; => {:id 1, :name "Ada", :role :admin}
(dissoc user :role)           ;; => {:id 1, :name "Ada"}
(update user :id inc)         ;; => {:id 2, :name "Ada", :role :member}
```

### Nested Maps: `get-in`, `assoc-in`, `update-in`
Real data is nested. Clojure handles deep immutable updates cleanly without manual cloning:

```clojure
(def order
  {:id 101
   :customer {:name "Lin" :address {:city "Portland"}}
   :items 2})

(get-in order [:customer :address :city])
;; => "Portland"

(assoc-in order [:customer :address :zip] "97201")
;; => {:id 101, :customer {:name "Lin", :address {:city "Portland", :zip "97201"}}, :items 2}

(update-in order [:items] + 3)
;; => {:id 101, :customer {:name "Lin", :address {:city "Portland"}}, :items 5}
```

### Working with Sets
Sets act as functions that return the matching item (truthy!) or `nil` (falsy!):

```clojure
(def allowed-roles #{:admin :editor})

(allowed-roles :admin)   ;; => :admin (truthy)
(allowed-roles :guest)   ;; => nil    (falsy)

(conj allowed-roles :viewer)  ;; => #{:admin :editor :viewer}
(disj allowed-roles :editor)  ;; => #{:admin}
```

> **Gotcha with `contains?`:** `(contains? [10 20 30] 20)` returns `false`! Why? Because `contains?` checks **keys/indices**, not values—for a vector `[10 20 30]`, the keys are indices `0`, `1`, `2`. Use `(contains? #{10 20 30} 20)` for membership.

---

## 3. Destructuring

Destructuring lets you unpack vectors and maps directly inside `let` bindings and `defn` parameter lists—no tedious `(get m :k)` chains.

### Sequential Destructuring (Vectors / Lists)
```clojure
(let [[first-item second-item & remaining] [10 20 30 40]]
  {:first first-item
   :second second-item
   :rest remaining})
;; => {:first 10, :second 20, :rest (30 40)}
```

Use `_` by convention for elements you want to ignore:
```clojure
(let [[_ y _] [1 2 3]] y) ;; => 2
```

### Associative Destructuring (Maps)
The `:keys` directive extracts keys matching the local symbol names, `:or` supplies defaults, and `:as` binds the whole map:

```clojure
(defn format-user
  [{:keys [name role]
    :or   {role :guest}
    :as   user}]
  (str name " (" (clojure.core/name role) ") - keys: " (count user)))

(format-user {:name "Ada" :id 1})
;; => "Ada (guest) - keys: 2"
```

---

## 4. Data-Oriented Thinking

Compare modeling a shopping cart item:

- **OO approach:** Define a `CartItem` class with private fields `sku`, `qty`, `unitPrice`, getters, setters, `equals`, `toString`, and a `withQuantity` copy constructor.
- **Clojure approach:** It's just `{:sku "BK-1" :qty 2 :unit-price 19.99}`. Every built-in function (`get-in`, `assoc`, `update`, `=`, `pr-str`, JSON encoders) already works on it!

---

## 5. Exercises

Open [`src/ufp/lesson03.clj`](../src/ufp/lesson03.clj) and implement:

1. `increment-score`: Increment a nested `:score` key for a player in a scoreboard map using `update-in`.
2. `summarize-order`: Use map destructuring (`:keys`, `:or`) to format a summary string.
3. `add-unique-tag`: Add a tag to a `:tags` set inside a post map (creating the set if missing).
4. `swap-ends`: Return a new vector with the first and last elements swapped (handling empty or 1-element vectors cleanly).

Run the tests with:
```bash
clj -M:test -e "(require 'ufp.lesson03-test) (clojure.test/run-tests 'ufp.lesson03-test)"
```
