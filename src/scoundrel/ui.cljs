(ns scoundrel.ui)

(def icons {:spades "♠️"
            :hearts "♥️"
            :diamonds "♦️"
            :clubs "♣️"})

(defn render-card [{:keys [rank suit] :as card} can-click?]
  [:div {:style {:cursor (when can-click? "pointer")
                 :width 100
                 :height 150
                 :display "flex"
                 :align-items "center"
                 :justify-content "center"
                 :border-radius 10
                 :color "black"
                 :background "rgb(240, 240, 240)"
                 :user-select :none}
         :on {:click (when can-click?
                       [[:actions/pick-card card]])}}
   [:div {:style {:font-size "32px"}} rank (get icons suit)]])

(defn status-panel [{:keys [hp max-hp room] :as state}]
  [:div.card
   [:div.header
    [:h1.title "Scoundrel"]
    [:span.stat-badge "Room #" room]]
   [:div.stats
    [:div.stat-badge "HP: " hp " / " max-hp]
    [:div.stat-badge "Deck: " (count (:deck state)) " cards left"]]
   [:div.actions
    [:button.btn.btn-danger
     {:on {:click [[:actions/take-damage 3]]}}
     "Take 3 damge"]
    [:button.btn.btn-primary
     {:on {:click [[:actions/heal 4]]}}
     "Heal 4 HP"]
    [:button.btn
     {:on {:click [[:actions/next-room]]}}
     "Go to next room"]
    [:button.btn
     {:on {:click [[:actions/reset]]}}
     "Restart"]]

   [:div {:style {:margin-top 25
                  :display "flex"
                  :gap 10}}
    (for [card (:hand state)]
      (render-card card true))]

   [:h5 "Weapon"]
   (when-let [weapon (:weapon state)]
     (render-card weapon false))])