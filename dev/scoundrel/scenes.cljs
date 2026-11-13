(ns scoundrel.scenes
  (:require [dataspex.core :as dataspex]
            [portfolio.replicant :refer-macros [defscene]]
            [portfolio.ui :as portfolio]
            [scoundrel.ui :as ui]))

(defscene full-health
  :title "Status Panel - Vida Cheia"
  (ui/status-panel
   {:hp 20
    :max-hp 20
    :room 1
    :deck-count 44}))

(defscene low-health
  :title "Status Panel - Vida Baixa"
  (ui/status-panel
   {:hp 4
    :max-hp 20
    :room 8
    :deck-count 12}))

(defn init []
  (dataspex/inspect "Portfolio Loaded" {:ready? true})
  (portfolio/start!
   {:config
    {:css-paths ["/css/styles.css"]
     :viewport/defaults
     {:background/background-color "#0f172a"}}}))

