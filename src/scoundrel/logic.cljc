(ns scoundrel.logic)

;; Todas as cartas, menos jokers e 1/11/12/13 vermelhos

(def deck
  (concat (for [rank (range 1 14)
                suit #{:spades :clubs}]
            {:rank rank :suit suit})
          (for [rank (range 2 11)
                suit #{:hearts :diamonds}]
            {:rank rank :suit suit})))

;; Todo:
;; You can choose to use the weapon or attack bare handed.
;; Show discarded cards? The rules says to put all discarded cards face down...
;; Show points (I believe it shows the sum of remaining monsters ranks)
;;     At the end if hp is zero, find all remaining monsters in deck and subtract their values from your life, this negative score is your score.
;;     If hp is not zero, score is equal to HP, or if you have a potion left in the hand it's HP + Potion.
;; Win/lose shows up before move/health down.
;; Should win if there's just one card left in the hand
;; Refactoring
;; Ace is 14. Seems too high for me, maybe add an option to use ace as 1.
;; Animations
;; Remove debug buttons
;; How to Play
;; Add tooltips to buttons

(defn show-next-room-button? [state]
  (and (<= (count (:hand state)) 1)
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
          (assoc :room (inc (:room state))
                 :hand (concat (:hand state)
                               (take cards-to-get (:deck state)))
                 :deck (drop cards-to-get (:deck state)))
          (dissoc :healed-in-room :fled)))))

;; Not happy with this... should we return a :win/:dead flag from picked-card?
(defn check-game-state [state]
  (if (zero? (:hp state))
    :dead
    (if (and (> (:hp state) 0) (empty? (:deck state)) (empty? (:hand state)))
      :win
      nil)))

(defn flee-room [state]
  (let [cards-in-hand (count (:hand state))]
    (if (or (< cards-in-hand 4) (:fled state) (is-dead state))
      state
      (-> state
          (assoc :room (inc (:room state))
                 :hand (take 4 (:deck state))
                 :deck (concat (drop 4 (:deck state)) (shuffle (:hand state)))
                 :fled true)
          (dissoc :healed-in-room)))))

(defn can-pick-card [state]
  (> (count (:hand state)) 1))