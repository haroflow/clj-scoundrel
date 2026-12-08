(ns scoundrel.ui 
  (:require
    [scoundrel.logic :as logic]))

(def icons {:spades "♠️"
            :hearts "♥️"
            :diamonds "♦️"
            :clubs "♣️"})

(defn render-card [{:keys [rank suit] :as card} can-click? weapon kill-list]
  (let [can-click-card? (and can-click?
                             (or (#{:hearts :diamonds} suit)
                                 (not weapon)))]
   [:div {:replicant/key card ; Without key it might emit :actions/pick-card on the next card as well.
         :style {:cursor (when can-click-card? "pointer")
                 :width 100
                 :height 150
                 :display "flex"
                 :flex-direction "column"
                 :align-items "center"
                 :justify-content "center"
                 :border-radius 10
                 :color "black"
                 :background "rgb(240, 240, 240)"
                 :user-select :none
                 :box-shadow "0px 2px 5px black"
                 :position :relative}
         :on {:click (when can-click-card? [[:actions/pick-card card]])}}
   [:div
    {:style {:font-size "32px"}}
    rank
    (get icons suit)]
   (when (and can-click? (#{:spades :clubs} suit) weapon)
     [:div {:style {:position :absolute
                    :bottom 15
                    :display :flex
                    :gap 5
                    :font-size 2}}
      [:button
       {:title (str "Fight barehanded. You will take " rank " damage.")
        :style {:cursor "pointer"}
        :on {:click [[:actions/pick-card card :barehanded]]}}
       "👊"]
      (let [last-kill-rank (:rank (last kill-list))
            can-use-weapon? (or (nil? last-kill-rank) (< rank last-kill-rank))]
        [:button
         {:title (if can-use-weapon?
                   (str "Fight with weapon. You will take " (max 0 (- rank (:rank weapon))) " damage.")
                   (str "Can't use weapon: monster (" rank ") must be weaker than last kill (" last-kill-rank ")"))
          :style {:cursor (when can-use-weapon? "pointer")}
          :on {:click (when can-use-weapon? [[:actions/pick-card card]])}
          :disabled (not can-use-weapon?)}
         "⚔️"])])]))

(defn render-hand [state]
  [:div {:style {:display "flex"
                 :gap 10}}
   (let [can-click? (logic/can-pick-card state)]
     (for [card (:hand state)]
       (render-card card can-click? (:weapon state) (:kill-list state))))])

(defn message-panel [game-state]
  [:div.overlay
   [:div.card
    (case game-state
      :win [:h1 "You escaped!"]
      :dead [:h1 "You died!"]
      [:h1 "Unknown state!"])
    [:button.btn.btn-block
     {:on {:click [[:actions/reset]]}}
     "Restart"]]])

(defn render-empty-deck []
  [:div {:style {:width 100
                 :height 150
                 :border "1px dashed #666"
                 :border-radius 10}}])

(defn render-card-back [state]
  (let [can-go-to-next-room? (logic/show-next-room-button? state)]
    [:div {:style {:width 100
                   :height 150
                   :border-radius 10
                   :overflow "hidden"
                   :background-image "url('img/card-back.png')"
                   :background-size "160%"
                   :background-position "center"
                   :user-select :none
                   :box-shadow "0px 2px 5px black"
                   :position :relative
                   :cursor (when can-go-to-next-room? :pointer)}
           :class (when can-go-to-next-room? :pulse)
           :on {:click (when can-go-to-next-room? [[:actions/next-room]])}}]))

(defn render-deck [state]
  [:div
   (if (> (count (:deck state)) 0)
     (render-card-back state)
     (render-empty-deck))
   [:div {:style {:text-align :center
                  :margin-top 10}}
    (str (count (:deck state)) " cards left")]])

(defn hp-panel [hp max-hp]
  [:div.stats
   {:style {:font-size "1.2rem"}}
   [:div.stat-badge
    (cond
      (= hp 0) "☠️ "
      (= hp max-hp) "♥️ "
      (< hp max-hp) "💔 ")
    hp " / " max-hp]])

(defn flee-button [state]
  (let [can-flee? (logic/show-flee-room-button? state)]
    [:button.btn
     {:disabled (not can-flee?)
      :on       {:click (when can-flee? [[:actions/flee-room]])}
      :title (when (not can-flee?) "You can't flee twice in a row.")}
     "Flee"]))

(defn debug-buttons []
  [:div
   [:button.btn.btn-danger
    {:on {:click [[:actions/take-damage 3]]}}
    "Take 3 damage"]
   [:button.btn.btn-primary
    {:on {:click [[:actions/heal 4]]}}
    "Heal 4 HP"]])

(defn restart-button []
  [:button.btn
   {:on {:click [[:actions/reset]]}}
   "Restart"])

(defn- weapon-panel [weapon kill-list]
  [:div
   [:h5 {:style {:margin-bottom 10}} "Equipped Weapon"]
   [:div
    {:style {:display    "flex"
             :gap        10}}
    (render-card weapon false false nil)
    [:div {:style {:position :relative}}
     (for [i (range (count kill-list))]
       (let [kill (get kill-list i)]
         [:div {:style {:position  :absolute
                        :transform (str "translateX(" (* i 40) "px)")}}
          (render-card kill false false nil)]))]]])

(defn main [{:keys [hp max-hp] :as state}]
  [:div.card
   [:div.header
    [:h1.title "Scoundrel"]
    (hp-panel hp max-hp)]
   [:div.actions
    (flee-button state)
    (restart-button)
    #_(debug-buttons)]
   [:div
    {:style {:display    :flex
             :margin-top 25}}
    (render-deck state)
    [:div {:style {:width 15}}]
    (render-hand state)]
   (when-let [weapon (:weapon state)]
     (weapon-panel weapon (:kill-list state)))
   (when-let [game-state (logic/check-game-state state)]
     (message-panel game-state))])