(ns scoundrel.core
  (:require [dataspex.core :as dataspex]
            [nexus.action-log :as action-log]
            [nexus.registry :as nxr]
            [replicant.dom :as r]
            [scoundrel.actions]
            [scoundrel.effects]
            [scoundrel.logic :as logic]
            [scoundrel.ui :as ui]))

(defonce store (atom (logic/initial-state)))

(nxr/register-system->state! deref)

(defn render! []
  (when-let [el (js/document.getElementById "app")]
    (r/render el (ui/main @store))))

(defn ^{:dev/after-load true :export true} reload []
  (render!))

(defn ^:export init []
  (dataspex/inspect "App State" store {:track-changes? true
                                       :history-limit 25})
  (action-log/inspect {:max-age {:hours 3}})
  (r/set-dispatch!
   (fn [dispatch-data actions]
     (nxr/dispatch store dispatch-data actions)))
  (add-watch store ::render (fn [_ _ _ _] (render!)))
  (render!))