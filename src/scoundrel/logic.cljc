(ns scoundrel.logic)

(def deck
  (concat (for [rank (range 1 14)
                suit #{:spades :clubs}]
            {:rank rank :suit suit})
          (for [rank (range 2 11)
                suit #{:hearts :diamonds}]
            {:rank rank :suit suit})))

(defn initial-state []
  (let [shuffled-deck (shuffle deck)]
    {:hp 20
     :max-hp 20
     :deck (drop 4 shuffled-deck)
     :hand (take 4 shuffled-deck)}))

(defn- is-alive? [hp]
  (pos? (or hp 0)))

(defn- is-dead? [hp]
  (not (is-alive? hp)))

(defn can-go-to-next-room? [{:keys [hand deck hp]}]
  (and (<= (count hand) 1)
       (pos? (count deck))
       (is-alive? hp)))

(defn can-flee? [{:keys [hand fled hp]}]
  (and (= 4 (count hand))
       (not fled)
       (is-alive? hp)))

(defn- remove-card-from-hand [hand card]
  (remove #{card} hand))

(defn- picked-health-potion [{:keys [healed-in-room hp hand] :as state}
                            {:keys [rank] :as card}]
  (assoc state
         :hp (if healed-in-room
               hp
               (min 20 (+ hp rank)))
         :healed-in-room true
         :hand (remove-card-from-hand hand card)))

(defn- picked-weapon [state card]
  (assoc state
         :weapon card
         :kill-list []
         :hand (remove-card-from-hand (:hand state) card)))

(defn- deduct-health [hp amount]
  (max 0 (- hp amount)))

(defn- fight-barehanded [{:keys [hp hand] :as state} {:keys [rank] :as card}]
  (assoc state
         :hp (deduct-health hp rank)
         :hand (remove-card-from-hand hand card)))

(defn- fight-with-weapon [{:keys [kill-list hp hand] :as state}
                          {:keys [rank] :as card}]
  (let [last-kill (last kill-list)
        can-use-weapon? (or (nil? last-kill) (> (:rank last-kill) rank))
        weapon-rank (some-> state :weapon :rank)
        health-lost (if can-use-weapon?
                      (max 0 (- rank weapon-rank))
                      rank)]
    (assoc state
           :hp (deduct-health hp health-lost)
           :kill-list (if can-use-weapon?
                        (conj (vec kill-list) card)
                        kill-list)
           :hand (remove-card-from-hand hand card))))

(defn- picked-monster [{:keys [weapon] :as state} card barehanded?]
  (if (and weapon (not barehanded?))
    (fight-with-weapon state card)
    (fight-barehanded state card)))

(defn picked-card
  ([state card]
   (picked-card state card nil))
  ([{:keys [hp] :as state} {:keys [suit] :as card} barehanded?]
   (cond
     (is-dead? hp) state
     (= suit :hearts) (picked-health-potion state card)
     (= suit :diamonds) (picked-weapon state card)
     :else (picked-monster state card barehanded?))))

(defn- fill-hand [hand deck]
  (let [cards-in-hand (count hand)
        cards-to-get (- 4 cards-in-hand)]
    {:hand (concat hand (take cards-to-get deck))
     :deck (drop cards-to-get deck)}))

(defn next-room [{:keys [hand deck] :as state}]
  (if (can-go-to-next-room? state)
    (let [{:keys [hand deck]} (fill-hand hand deck)]
      (-> state
          (assoc :hand hand :deck deck)
          (dissoc :healed-in-room :fled)))
    state))

(defn- is-monster? [{:keys [suit]}]
  (contains? #{:spades :clubs} suit))

(defn- is-potion-or-weapon? [{:keys [suit]}]
  (contains? #{:hearts :diamonds} suit))

(defn check-game-state [{:keys [hp deck hand]}]
  (cond
    (is-dead? hp)
    :dead
    
    (and (is-alive? hp)
         (empty? deck)
         (<= (count hand) 1)
         (or (nil? (first hand))
             (is-potion-or-weapon? (first hand))))
    :win

    :else
    nil))

(defn flee-room [{:keys [hand deck] :as state}]
  (if (can-flee? state)
    (let [new-deck (concat deck (shuffle hand))]
      (-> state
          (assoc :hand (take 4 new-deck)
                 :deck (drop 4 new-deck)
                 :fled true)
          (dissoc :healed-in-room)))
    state))

(defn can-pick-card? [{:keys [hand deck]}]
  (let [cards-in-hand (count hand)]
    (cond
      (> cards-in-hand 1) true
      (and (= cards-in-hand 1) (is-monster? (first hand)) (empty? deck)) true
      :else false)))