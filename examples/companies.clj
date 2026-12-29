(ns companies
  (:require [edgar.api :as e]
            [tech.v3.dataset :as ds]))

;;; panel
(def panel
  (e/panel ["AAPL" "MSFT" "GOOG"]
           :concept ["Assets" "NetIncomeLoss"]
           :form "10-K"
           :start-date "2024-01-01"))

(e/pivot panel)

;;; failed
(:failed (meta (e/panel ["AAPL" "NOSUCH"] :concept "Assets")))

;;; frame
(-> (e/frame "Assets" "CY2023Q4I")
    (ds/sort-by-column :val >)
    (ds/select-columns [:entityName :val])
    (ds/head 5))

;;; concepts
(-> (e/concepts "AAPL")
    (ds/filter-column :concept #(re-find #"^Revenue" %))
    (ds/select-columns [:concept :label]))
