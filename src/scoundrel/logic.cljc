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
;; Can't use 2 potions in the same room
;; Next room button only appears when hand has 0 or 1 cards
;; Flee button appears if Next Room button is invisible.
;; Flee shuffles the hand, then puts on the bottom of deck
;; Can't flee twice in a row
;; Show discared cards
;; Show points (I believe it shows the sum of remaining monsters ranks)
;; Refactoring

(defn picked-card [state {:keys [rank suit] :as card}]
  (if (zero? (or (:hp state) 0))
    state
    (let [state (assoc state :hand (remove #(= % card) (:hand state)))]
      (cond
        (= suit :hearts)
        (assoc state :hp (min 20 (+ (:hp state) rank)))

        (= suit :diamonds)
        (assoc state :weapon card
               :kill-list [])

        :else
        (if (:weapon state)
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
                                (:kill-list state))))
          (assoc state :hp (max 0 (- (:hp state) rank))))))))

(defn next-room [state]
  (let [cards-in-hand (count (:hand state))
        cards-to-get (- 4 cards-in-hand)]
    (if (> cards-in-hand 1)
      state
      (assoc state
             :room (inc (:room state))
             :hand (concat (:hand state)
                           (take cards-to-get (:deck state)))
             :deck (drop cards-to-get (:deck state))))))

(defn check-game-state [state]
  (if (zero? (:hp state))
    :dead
    (if (and (> (:hp state) 0) (empty? (:deck state)) (empty? (:hand state)))
      :win
      nil)))