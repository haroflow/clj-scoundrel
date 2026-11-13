(ns scoundrel.actions 
  (:require
   [nexus.registry :as nxr]
   [scoundrel.data :as store]
   [scoundrel.logic :as logic]))

;; --- Actions (pure expansions) ---
(nxr/register-action!
 :actions/take-damage
 (fn [state amount]
   [[:effects/save [:hp] (max 0 (- (:hp state) amount))]]))

(nxr/register-action!
 :actions/heal
 (fn [state amount]
   [[:effects/save [:hp] (min (:max-hp state) (+ (:hp state) amount))]]))

(nxr/register-action!
 :actions/next-room
 (fn [state]
   [[:effects/save [:room] (inc (:room state))]
    [:effects/save [:deck-count] (max 0 (- (:deck-count state) 4))]]))

(nxr/register-action!
 :actions/reset
 (fn [_state]
   [[:effects/reset (store/initial-state)]]))

(nxr/register-action!
 :actions/pick-card
 (fn [state card]
   (println "picked card!" card)
   (let [new-state (logic/picked-card state card)]
     [[:effects/reset new-state]])))