(ns ufp.lesson07)

(defmulti format-event
  "Formats an event map based on its :type (:click, :purchase, or :default)."
  :type)

(defmethod format-event :click [{:keys [target]}]
  (str "Click on " target))

(defmethod format-event :purchase [{:keys [amount]}]
  (str "Purchase of $" amount))

(defmethod format-event :default [_]
  "Unknown event")

(defprotocol Describable
  "Returns a human-readable description of a value."
  (describe [this]))

(extend-protocol Describable
  String
  (describe [s] (str "string(len=" (count s) ")"))

  Long
  (describe [n] (str "integer(" n ")"))

  clojure.lang.IPersistentVector
  (describe [v] (str "vector(count=" (count v) ")")))

(defrecord UserRecord [username role]
  Describable
  (describe [_]
    (str "user(" username ":" (name role) ")")))

(defmulti route-request
  "Routes a request map {:method :path} by dispatching on [(:method req) (:path req)]."
  (fn [req] [(:method req) (:path req)]))

(defmethod route-request [:get "/health"] [_]
  {:status 200 :body "ok"})

(defmethod route-request [:post "/orders"] [_]
  {:status 201 :body "created"})

(defmethod route-request :default [_]
  {:status 404 :body "not found"})
