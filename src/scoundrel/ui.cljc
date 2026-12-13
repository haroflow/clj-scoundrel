(ns scoundrel.ui
  (:require
   [scoundrel.logic :as logic]))

(def icons {:spades "♠️"
            :hearts "♥️"
            :diamonds "♦️"
            :clubs "♣️"})

(defn render-fight-buttons [{:keys [rank suit] :as card} can-click? weapon kill-list]
  (when (and can-click? (#{:spades :clubs} suit) weapon)
    [:div.fight-buttons
     [:button
      {:title (str "Fight barehanded. You will take " rank " damage.")
       :on {:click [[:actions/pick-card card :barehanded]]}}
      "👊"]
     (let [last-kill-rank (:rank (last kill-list))
           can-use-weapon? (or (nil? last-kill-rank) (< rank last-kill-rank))]
       [:button
        {:title (if can-use-weapon?
                  (str "Fight with weapon. You will take " (max 0 (- rank (:rank weapon))) " damage.")
                  (str "Can't use weapon: monster (" rank ") must be weaker than last kill (" last-kill-rank ")"))
         :on {:click (when can-use-weapon? [[:actions/pick-card card]])}
         :disabled (not can-use-weapon?)}
        "⚔️"])]))

(defn render-card [{:keys [rank suit] :as card} can-click? weapon kill-list]
  (let [can-click-card? (and can-click?
                             (or (#{:hearts :diamonds} suit)
                                 (not weapon)))]
    [:div.card {:replicant/key card ; Without key it might emit :actions/pick-card on the next card as well.
                :replicant/mounting {:class :mounting}
                :replicant/unmounting {:class :unmounting}
                :class (when can-click-card? :clickable)
                :on {:click (when can-click-card? [[:actions/pick-card card]])}}
     [:div.card-label
      rank
      (get icons suit)]
     (render-fight-buttons card can-click? weapon kill-list)]))

(defn render-hand [state]
  [:div.hand
   (let [can-click? (logic/can-pick-card state)]
     (for [card (:hand state)]
       (render-card card can-click? (:weapon state) (:kill-list state))))])

(defn message-panel [game-state]
  [:div.overlay
   {:replicant/mounting {:class :mounting}
    :replicant/unmounting {:class :unmounting}
    :class (when (= :dead game-state) :dead)}
   [:div.message-panel
    (case game-state
      :win [:h1 "You escaped!"]
      :dead [:h1 "You died!"]
      [:h1 "Unknown state!"])
    [:button.btn.btn-block
     {:on {:click [[:actions/reset]]}}
     "Restart"]]])

(defn render-empty-deck []
  [:div.empty-deck])

(defn render-card-back [state]
  (let [can-go-to-next-room? (logic/show-next-room-button? state)]
    [:div.card-back
     {:class (when can-go-to-next-room? [:pulse :clickable])
      :on {:click (when can-go-to-next-room? [[:actions/next-room]])}}]))

(defn render-deck [state]
  [:div
   (if (> (count (:deck state)) 0)
     (render-card-back state)
     (render-empty-deck))
   [:div.deck-count
    (str (count (:deck state)) " cards left")]])

(defn hp-panel [hp max-hp]
  [:div.stats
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
      :on {:click (when can-flee? [[:actions/flee-room]])}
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
  [:div.weapon-panel
   [:h5 "Equipped Weapon"]
   [:div.weapon-cards
    (render-card weapon false false nil)
    [:div.kill-list
     (for [i (range (count kill-list))]
       (let [kill (get kill-list i)]
         [:div.kill-card {:style {:transform (str "translateX(" (* i 40) "px)")}}
          (render-card kill false false nil)]))]]])

(defn main [{:keys [hp max-hp] :as state}]
  [:div.container
   [:div.header
    [:h1.title "Scoundrel"]
    (hp-panel hp max-hp)]
   [:div.actions
    (flee-button state)
    (restart-button)
    #_(debug-buttons)]
   [:div.board
    (render-deck state)
    (render-hand state)]
   (when-let [weapon (:weapon state)]
     (weapon-panel weapon (:kill-list state)))
   (when-let [game-state (logic/check-game-state state)]
     (message-panel game-state))])