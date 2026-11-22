(ns scoundrel.scenes
  (:require [dataspex.core :as dataspex]
            [portfolio.replicant :refer-macros [defscene]]
            [portfolio.ui :as portfolio]
            [replicant.dom :as r]
            [scoundrel.logic :as logic]
            [scoundrel.ui :as ui]))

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

(defscene cards1
  :title "Cards - clickable"
  [:div
   {:style {:display "flex" :flex-wrap "wrap" :gap "1rem"}}
   (map #(ui/render-card % true true nil) (sort-by (juxt :suit :rank) logic/deck))])

(defscene cards2
  :title "Cards - not clickable"
  [:div
   {:style {:display "flex" :flex-wrap "wrap" :gap "1rem"}}
   (map #(ui/render-card % false false nil) (sort-by (juxt :suit :rank) logic/deck))])

(defscene hand
  :title "Hand"
  [:div
   (ui/render-hand {:hand (take 4 logic/deck)})
   (ui/render-hand {:hand (take 3 logic/deck)})
   (ui/render-hand {:hand (take 2 logic/deck)})
   [:p "Can't pick the last card:"]
   (ui/render-hand {:hand (take 1 logic/deck)})
   (ui/render-hand {:hand [{:rank 1 :suit :hearts}]})])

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

