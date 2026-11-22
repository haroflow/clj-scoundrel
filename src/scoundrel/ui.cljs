(ns scoundrel.ui 
  (:require
    [scoundrel.logic :as logic]))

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
                 :user-select :none
                 :box-shadow "0px 2px 5px black"}
         :on {:click (when can-click?
                       [[:actions/pick-card card]])}}
   [:div {:style {:font-size "32px"}} rank (get icons suit)]])

(defn render-hand [state]
  [:div {:style {:margin-top 25
                 :display "flex"
                 :gap 10}}
   (let [can-click? (logic/can-pick-card state)]
     (for [card (:hand state)]
       (render-card card can-click?)))])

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
     "Take 3 damage"]
    [:button.btn.btn-primary
     {:on {:click [[:actions/heal 4]]}}
     "Heal 4 HP"]
    (when (logic/show-next-room-button? state) ; maybe show disabled button with tooltip?
      [:button.btn
       {:on {:click [[:actions/next-room]]}}
       "Go to next room"])
    (when (logic/show-flee-room-button? state) ; maybe show disabled button with tooltip?
      [:button.btn
       {:on {:click [[:actions/flee-room]]}}
       "Flee!"])
    [:button.btn
     {:on {:click [[:actions/reset]]}}
     "Restart"]]

   (render-hand state)

   [:h5 "Weapon"]
   [:div
    {:style {:margin-top 25
             :display "flex"
             :gap 10}}
    (when-let [weapon (:weapon state)]
      (render-card weapon false))

    [:div {:style {:display "flex"
                   :gap 30}}
     (for [i (range (count (:kill-list state)))]
       (let [kill (get (:kill-list state) i)]
         [:div {:style {:position :absolute
                        :transform (str "translateX(" (* i 40) "px)")}}
          (render-card kill false)]))]]])