(ns point-in-time
  (:require [edgar.api :as e]
            [tech.v3.dataset :as ds]))

;;; before
(-> (e/income "AAPL" :as-of "2009-12-31" :shape :wide)
    (ds/select-columns [:end "Net Income"])
    (ds/head 3))

;;; after
(-> (e/income "AAPL" :as-of "2010-01-31" :shape :wide)
    (ds/select-columns [:end "Net Income"])
    (ds/head 3))

;;; everywhere :no-output
(e/financials "AAPL" :as-of "2022-01-01")
(e/ratios "AAPL" :as-of "2022-01-01")
(e/panel ["AAPL" "MSFT"] :concept "Assets" :as-of "2022-01-01")

;;; facts
(-> (e/facts "AAPL" :concept "Assets" :form "10-K")
    (ds/filter-column :filed #(neg? (compare (str %) "2022-01-01")))
    (ds/select-columns [:end :val :filed])
    (ds/head 2))
