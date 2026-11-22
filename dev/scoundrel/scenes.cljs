(ns scoundrel.scenes
  (:require [dataspex.core :as dataspex]
            [portfolio.replicant :refer-macros [defscene]]
            [portfolio.ui :as portfolio]
            [scoundrel.ui :as ui]
            [replicant.dom :as r]))

(defscene full-health
  :title "Status Panel - Full health"
  (ui/status-panel
   {:hp 20
    :max-hp 20
    :room 1
    :deck-count 44}))

(defscene low-health
  :title "Status Panel - Low health"
  (ui/status-panel
   {:hp 4
    :max-hp 20
    :room 8
    :deck-count 12}))

(defn- cards [can-click?]
  (for [suit #{:hearts :spades :diamonds :clubs}
        rank (range 1 14)]
    (ui/render-card {:rank rank :suit suit} can-click?)))

(defscene cards1
  :title "Cards - clickable"
  [:div
   {:style {:display "flex" :flex-wrap "wrap" :gap "1rem"}}
   (cards false)])

(defscene cards2
  :title "Cards - not clickable"
  [:div
   {:style {:display "flex" :flex-wrap "wrap" :gap "1rem"}}
   (cards true)])

(defn init []
  (dataspex/inspect "Portfolio Loaded" {:ready? true})
  (r/set-dispatch!
   (fn [_dom-event action]
     (println "Dispatching action:" action)))
  (portfolio/start!
   {:config
    {:css-paths ["/css/styles.css"]
     :viewport/defaults
     {:background/background-color "#0f172a"}}}))

