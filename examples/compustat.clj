(ns compustat
  (:require [edgar.api :as e]
            [tech.v3.dataset :as ds]))

;;; rates
(-> (for [statement [:income :balance]
          [item rate] (-> (e/reclass-rules statement) :validation :targets)]
      (assoc rate :item item))
    (ds/->dataset)
    (ds/select-columns [:item :rate :n :no-value])
    (ds/sort-by-column :rate >))

;;; rows
(-> (e/balance "AAPL" :view :compustat)
    (ds/filter-column :method #(= :reclassified %))
    (ds/select-columns [:end :line-item :val :match-rate])
    (ds/head 5))

;;; reliable :no-output
(-> (e/balance "AAPL" :view :compustat)
    (ds/filter-column :match-rate #(or (nil? %) (>= % 0.8))))
