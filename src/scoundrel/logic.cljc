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

(defn show-next-room-button? [state]
  (and (<= (count (:hand state)) 1)
       (> (count (:deck state)) 0)
       (> (get state :hp 0) 0)))

(defn show-flee-room-button? [state]
  (and (= (count (:hand state)) 4)
       (not (:fled state))))

(defn remove-card-from-hand [hand card]
  (remove #{card} hand))

(defn is-dead [state]
  (zero? (or (:hp state) 0)))

(defn picked-health-card [state card]
  (assoc state
         :hp (if (:healed-in-room state)
               (:hp state)
               (min 20 (+ (:hp state) (:rank card))))
         :healed-in-room true
         :hand (remove-card-from-hand (:hand state) card)))

(defn picked-diamonds-card [state card]
  (assoc state
         :weapon card
         :kill-list []
         :hand (remove-card-from-hand (:hand state) card)))

;; TODO refactor
(defn picked-spades-or-clubs-card [state {:keys [rank] :as card} opt]
  (if (and (:weapon state) (not= :barehanded opt))
    (assoc state
           :hp (max 0 (let [wr (some-> state :weapon :rank)
                            last-kill (last (:kill-list state))]
                        (if (or (nil? last-kill) (> (:rank last-kill) rank))
                          (- (:hp state) (if (>= wr rank)
                                           0
                                           (- rank wr)))
                          (- (:hp state) rank))))
           :kill-list (let [last-kill (last (:kill-list state))]
                        (if (or (nil? last-kill) (> (:rank last-kill) rank))
                          (conj (vec (:kill-list state)) card)
                          (:kill-list state)))
           :hand (remove-card-from-hand (:hand state) card))
    (assoc state
           :hp (max 0 (- (:hp state) rank))
           :hand (remove-card-from-hand (:hand state) card))))

(defn picked-card
  ([state card]
   (picked-card state card nil))
  ([state {:keys [suit] :as card} opt]
   (cond
     (is-dead state) state
     (= suit :hearts) (picked-health-card state card)
     (= suit :diamonds) (picked-diamonds-card state card)
     :else (picked-spades-or-clubs-card state card opt))))

;; TODO maybe rename show-next-room-button? to can-go-to-next-room? and use it here
(defn next-room [state]
  (let [cards-in-hand (count (:hand state))
        cards-to-get (- 4 cards-in-hand)]
    (if (or (> cards-in-hand 1) (is-dead state))
      state
      (-> state
          (assoc :hand (concat (:hand state)
                               (take cards-to-get (:deck state)))
                 :deck (drop cards-to-get (:deck state)))
          (dissoc :healed-in-room :fled)))))

(defn is-black-card? [{:keys [suit]}]
  (and suit (contains? #{:spades :clubs} suit)))

(defn is-red-card? [{:keys [suit]}]
  (and suit (contains? #{:hearts :diamonds} suit)))

;; Not happy with this... should we return a :win/:dead flag from picked-card?
(defn check-game-state [{:keys [hp deck hand]}]
  (cond
    (zero? hp) :dead
    (and (> hp 0) (empty? deck) (<= (count hand) 1)
         (or (is-red-card? (first hand)) (nil? (first hand)))) :win
    :else nil))

(defn flee-room [state]
  (let [cards-in-hand (count (:hand state))]
    (if (or (< cards-in-hand 4) (:fled state) (is-dead state))
      state
      (let [new-deck (concat (:deck state) (shuffle (:hand state)))]
        (-> state
            (assoc :hand (take 4 new-deck)
                   :deck (drop 4 new-deck)
                   :fled true)
            (dissoc :healed-in-room))))))

(defn can-pick-card [{:keys [hand deck]}]
  (let [cards-in-hand (count hand)]
    (cond
      (> cards-in-hand 1) true
      (and (= cards-in-hand 1) (is-black-card? (first hand)) (empty? deck)) true
      :else false)))