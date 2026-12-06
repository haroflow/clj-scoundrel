(ns scoundrel.effects 
  (:require
    [nexus.registry :as nxr]))

(nxr/register-effect!
 :effects/save
 (fn [_ system path value]
   (swap! system assoc-in path value)))

(nxr/register-effect!
 :effects/reset
 (fn [_ system value]
   (reset! system value)))

(nxr/register-effect!
 :effects/alert
 (fn [_ _system msg]
   (js/setTimeout #(js/alert msg) 0))) ; Trigger after redraw