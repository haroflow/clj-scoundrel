(ns scoundrel.scenes
  (:require [dataspex.core :as dataspex]
            [portfolio.replicant :refer-macros [defscene]]
            [portfolio.ui :as portfolio]
            [replicant.dom :as r]
            [scoundrel.logic :as logic]
            [scoundrel.ui :as ui]))

(defscene full-health
  :title "Game UI"
  (ui/main (logic/initial-state)))

(defscene message-panel-win
  :title "Game UI - Win"
  (ui/main (assoc (logic/initial-state) :hand [{:rank 1 :suit :hearts}] :deck [])))

(defscene message-panel-dead
  :title "Game UI - Dead"
  (ui/main
   (assoc (logic/initial-state) :hp 0)))

(defscene how-to-play
  :title "Game UI - How to Play"
  (ui/main
   (assoc (logic/initial-state) :show-how-to-play true)))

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
  [:div {:style {:display :flex :flex-direction :column :gap 10}}
   (ui/render-hand {:hand (take 4 logic/deck)})
   (ui/render-hand {:hand (take 3 logic/deck)})
   (ui/render-hand {:hand (take 2 logic/deck)})
   [:p "Can't pick the last card:"]
   (ui/render-hand {:hand (take 1 logic/deck)})
   (ui/render-hand {:hand [{:rank 1 :suit :hearts}]})])

(defscene hp-panel
  :title "HP Panel"
  [:div {:style {:display :flex :flex-direction :column :gap 10}}
   (ui/hp-panel 20 20)
   (ui/hp-panel 10 20)
   (ui/hp-panel 0 20)])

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

