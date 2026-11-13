(ns scoundrel.logic)

;; Todas as cartas, menos jokers e 1/11/12/13 vermelhos

(def deck
  (concat (for [rank (range 1 14)
                suit #{:spades :clubs}]
            {:rank rank :suit suit})
          (for [rank (range 2 11)
                suit #{:hearts :diamonds}]
            {:rank rank :suit suit})))

(defn picked-card [state {:keys [rank suit] :as card}]
  (cond-> state
    (= suit :hearts)
    (assoc :hp (min 20 (+ (:hp state) rank)))

    (= suit :diamonds)
    (assoc :weapon card)
    
    true
    (assoc :hand (remove #(= % card) (:hand state)))))