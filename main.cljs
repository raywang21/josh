(ns main
  (:require
    [reagent.core :as r]
    [reagent.dom :as rdom]))

;; Dashboard状态管理
(defonce dashboard-state (r/atom {:current-view :two-counters}))

;; 双计数器状态和函数
(defonce two-counters-state (r/atom {:counter1 0 :counter2 0}))

(defn increment-two-counter [counter-key]
  (swap! two-counters-state update counter-key inc))

(defn decrement-two-counter [counter-key]
  (swap! two-counters-state update counter-key dec))

(defn get-two-counter-value [counter-key]
  (get @two-counters-state counter-key))

;; 四计数器状态和函数
(defonce four-counters-state (r/atom {:counter1 0 :counter2 0 :counter3 0 :counter4 0}))

(defn increment-four-counter [counter-key]
  (swap! four-counters-state update counter-key inc))

(defn decrement-four-counter [counter-key]
  (swap! four-counters-state update counter-key dec))

(defn get-four-counter-value [counter-key]
  (get @four-counters-state counter-key))

;; 双计数器组件
(defn two-counters-component []
  [:div.counter-app
   [:h2 "双计数器应用"]
   [:div.counter-section
    [:h3 "计数器 1"]
    [:div.counter-controls
     [:p "当前值: " (get-two-counter-value :counter1)]
     [:button {:on-click #(increment-two-counter :counter1)} "增加"]
     [:button {:on-click #(decrement-two-counter :counter1)} "减少"]]]
   [:div.counter-section
    [:h3 "计数器 2"]
    [:div.counter-controls
     [:p "当前值: " (get-two-counter-value :counter2)]
     [:button {:on-click #(increment-two-counter :counter2)} "增加"]
     [:button {:on-click #(decrement-two-counter :counter2)} "减少"]]]
   [:div.state-display "状态: " (pr-str @two-counters-state)]])

;; 四计数器组件
(defn four-counters-component []
  [:div.counter-app
   [:h2 "四计数器应用"]
   [:div.counter-section
    [:h3 "计数器 1"]
    [:div.counter-controls
     [:p "当前值: " (get-four-counter-value :counter1)]
     [:button {:on-click #(increment-four-counter :counter1)} "增加"]
     [:button {:on-click #(decrement-four-counter :counter1)} "减少"]]]
   [:div.counter-section
    [:h3 "计数器 2"]
    [:div.counter-controls
     [:p "当前值: " (get-four-counter-value :counter2)]
     [:button {:on-click #(increment-four-counter :counter2)} "增加"]
     [:button {:on-click #(decrement-four-counter :counter2)} "减少"]]]
   [:div.counter-section
    [:h3 "计数器 3"]
    [:div.counter-controls
     [:p "当前值: " (get-four-counter-value :counter3)]
     [:button {:on-click #(increment-four-counter :counter3)} "增加"]
     [:button {:on-click #(decrement-four-counter :counter3)} "减少"]]]
   [:div.counter-section
    [:h3 "计数器 4"]
    [:div.counter-controls
     [:p "当前值: " (get-four-counter-value :counter4)]
     [:button {:on-click #(increment-four-counter :counter4)} "增加"]
     [:button {:on-click #(decrement-four-counter :counter4)} "减少"]]]
   [:div.state-display "状态: " (pr-str @four-counters-state)]])

;; 侧边栏组件
(defn sidebar []
  [:div.sidebar
   [:h3 "菜单"]
   [:button 
    {:on-click #(reset! dashboard-state {:current-view :two-counters})}
    "双计数器"]
   [:button 
    {:on-click #(reset! dashboard-state {:current-view :four-counters})}
    "四计数器"]])

;; 主内容区域组件
(defn main-content []
  (let [current-view (:current-view @dashboard-state)]
    [:div.main-content
     (cond
       (= current-view :two-counters) [two-counters-component]
       (= current-view :four-counters) [four-counters-component]
       :else [:p "请选择一个应用"])]))

;; 主Dashboard组件
(defn dashboard []
  [:div.dashboard-container
   [sidebar]
   [main-content]])

;; 渲染应用到DOM
(rdom/render [dashboard] (.getElementById js/document "app"))
