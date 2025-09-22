(ns main
  (:require
    [reagent.core :as r]
    [reagent.dom :as rdom]))

(defonce state (r/atom nil))

(print 0 "Hello from main.cljs!")
@state

(defn app []
  [:main
   [:h1 "Hello111"]
   [:pre "State: " (pr-str @state)]
   [:button
    {:on-click #(swap! state update :counter inc)}
    "Increment"]])

(rdom/render [app] (.getElementById js/document "app"))
