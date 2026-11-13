(ns scoundrel.core
  (:require [dataspex.core :as dataspex]
            [nexus.registry :as nxr]
            [replicant.dom :as r]
            [scoundrel.actions]
            [scoundrel.effects]
            [scoundrel.data :as store]
            [scoundrel.ui :as ui]))

(nxr/register-system->state! deref)

(defn render! []
  (when-let [el (js/document.getElementById "app")]
    (r/render el [:main.container (ui/status-panel @store/store)])))

(defn reload! []
  (render!))

(defn init []
  (dataspex/inspect "App State" store/store)
  (r/set-dispatch!
   (fn [dispatch-data actions]
     (nxr/dispatch store/store dispatch-data actions)))
  (add-watch store/store ::render (fn [_ _ _ _] (render!)))
  (render!))

