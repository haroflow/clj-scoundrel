(ns scoundrel.data 
  (:require
    [scoundrel.logic :as logic]))

(defn initial-state []
  (let [deck (shuffle logic/deck)]
    {:hp 20
     :max-hp 20
     :room 1
     :deck (drop 4 deck)
     :hand (take 4 deck)}))

(defonce store (atom (initial-state)))