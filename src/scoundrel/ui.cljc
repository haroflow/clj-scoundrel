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

(defn how-to-play-button []
  [:button.btn
   {:on {:click [[:actions/show-how-to-play]]}}
   "How to play"])

(defn how-to-play-panel []
  [:div.overlay
   {:replicant/mounting {:class :mounting}
    :replicant/unmounting {:class :unmounting}}
   [:div.overlay-backdrop
    {:on {:click [[:actions/hide-how-to-play]]}}]
   [:div.how-to-play-panel.panel
    [:button.btn.btn-close
     {:on {:click [[:actions/hide-how-to-play]]}}
     "x"]
    [:h2 "How to play Scoundrel"]
    [:p "See "
     [:a {:style {:color "white"}
          :target :_blank
          :href "http://stfj.net/?work=scoundrel"} "the official site"]
     " for the original rules."]
    [:p "You are in a dungeon and must survive all monsters."]
    [:h3 "Starting the game"]
    [:p "You start with 44 cards in the deck and 20 hit points:"]
    (hp-panel 20 20)
    [:p "You draw the first hand of 4 cards from the deck:"]
    [:ul
     [:li "Spades and Clubs are Monsters. The number is the damage you take if you fight them barehanded."]
     [:li "Hearts are Health potions. The number is the amount you heal."]
     [:li "Diamonds are Weapons. You can use to lower the damage taken."]]
    [:div.flex
     (render-card {:suit :spades :rank 9} false nil nil)
     (render-card {:suit :clubs :rank 10} false nil nil)
     (render-card {:suit :hearts :rank 5} false nil nil)
     (render-card {:suit :diamonds :rank 8} false nil nil)]
    [:h3 "Fleeing"]
    [:p "At the beginning of each hand you may choose to Flee:"]
    [:ul
     [:li "The hand is shuffled and put in the bottom of the deck. That means you will have to face them later!"]
     [:li "You can't flee twice in a row."]]
    [:h3 "Turns"]
    [:p "If you choose to stay you have to deal with 3 of the cards in the hand, the fourth stays for the next turn."]
    [:p "When the hand has only one card left, you must draw 3 cards from the top of the deck."]
    [:p "Choose wisely which card you use, for example, you can leave a health potion for the next hand!"]
    [:h3 "Health Potions"]
    (render-card {:suit :hearts :rank 5} false nil nil)
    [:p "If you choose a Health Potion you heal by the amount given on the card."]
    [:p "You health is limited to 20 HP."]
    [:p "If you already used a health potion in this hand, you may consume another health potion but it won't heal you."]
    [:h3 "Weapons"]
    (render-card {:suit :diamonds :rank 8} false nil nil)
    [:p "If you choose a weapon you will equip it. You can only have one weapon equipped at a time, so the previous equipped weapon is discarded."]
    [:p "You can choose to use a weapon when attacking monsters, to reduce the damage you take."]
    [:h3 "Monsters"]
    [:div.flex
     (render-card {:suit :spades :rank 9} false nil nil)
     (render-card {:suit :clubs :rank 10} false nil nil)]
    [:p "If you choose a Monster you take damage by the amount given on the card."]
    [:p "If you have a weapon equipped, you can choose to fight barehanded and take the whole damage or use the weapon to reduce the damage."]
    [:p "To reduce the damage with a weapon, you must follow these rules:"]
    [:ul
     [:li "If the weapon has a number equal or higher than the monster, you kill the monster and take no damage."]
     [:li "If the weapon has a number lower than the monster, you still kill the monster but you will take the difference in damage, e.g: Weapon is 10 and Monster is 13, you will take 3 damage."]
     [:li "If the weapon already killed a monster it is considered damaged, you can only use the weapon on monsters with a lower number than the last kill. To reset you must equip a new weapon."]]
    [:h3 "Dying"]
    [:p "If your life reaches zero you die and the game is over!"]
    [:h3 "Winning"]
    [:p "You win when there are no cards left in the deck!"]
    
    ]])

(defn main [{:keys [hp max-hp] :as state}]
  [:div.container.panel
   [:div.header
    [:h1.title "Scoundrel"]
    (hp-panel hp max-hp)]
   [:div.actions
    (flee-button state)
    (restart-button)
    (how-to-play-button)
    #_(debug-buttons)]
   [:div.board
    (render-deck state)
    (render-hand state)]
   (when-let [weapon (:weapon state)]
     (weapon-panel weapon (:kill-list state)))
   (when-let [game-state (logic/check-game-state state)]
     (message-panel game-state))
   (when (true? (:show-how-to-play state))
     (how-to-play-panel))])