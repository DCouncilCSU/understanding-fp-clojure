(ns ufp.lesson07)

;; 1. Multimethod dispatching on :type
(defmulti format-event
  "Formats an event map based on its :type (:click, :purchase, or :default)."
  :type)

;; TODO: Implement `defmethod` for :click -> "Click on <:target>"
;; TODO: Implement `defmethod` for :purchase -> "Purchase of $<:amount>"
;; TODO: Implement `defmethod` for :default -> "Unknown event"

;; 2. Protocol & extensions
(defprotocol Describable
  "Returns a human-readable description of a value."
  (describe [this]))

;; TODO: Use `extend-protocol Describable` for:
;;   String                      -> "string(len=<count>)"
;;   Long                        -> "integer(<n>)"
;;   clojure.lang.IPersistentVector -> "vector(count=<count>)"

;; 3. Record implementing Describable
;; TODO: Define `UserRecord` with fields [username role] implementing `Describable`
;;       so `(describe (->UserRecord "ada" :admin))` returns "user(ada:admin)"
(defrecord UserRecord [username role])

;; 4. Multi-value dispatch multimethod
(defmulti route-request
  "Routes a request map {:method :path} by dispatching on [(:method req) (:path req)]."
  (fn [req] [(:method req) (:path req)]))

;; TODO: Implement `defmethod` for:
;;   [:get "/health"]  -> {:status 200 :body "ok"}
;;   [:post "/orders"] -> {:status 201 :body "created"}
;;   :default          -> {:status 404 :body "not found"}

(comment
  (format-event {:type :click :target "#buy"})
  (describe "clojure")
  (describe (->UserRecord "ada" :admin))
  (route-request {:method :get :path "/health"}))
