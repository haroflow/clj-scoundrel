(ns scoundrel.actions
  (:require
   [nexus.registry :as nxr]
   [scoundrel.logic :as logic]))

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
   [[:effects/reset (logic/next-room state)]]))

(nxr/register-action!
 :actions/reset
 (fn [_state]
   [[:effects/reset (logic/initial-state)]]))

(nxr/register-action!
 :actions/pick-card
 (fn [state card opt]
   (println "picked card!" card opt)
   (let [new-state (logic/picked-card state card opt)]
     [[:effects/reset new-state]])))

(nxr/register-action!
 :actions/flee-room
 (fn [state]
   [[:effects/reset (logic/flee-room state)]]))

(nxr/register-action!
 :actions/show-how-to-play
 (fn [_state]
   [[:effects/save [:show-how-to-play] true]]))

(nxr/register-action!
 :actions/hide-how-to-play
 (fn [_state]
   [[:effects/save [:show-how-to-play] false]]))