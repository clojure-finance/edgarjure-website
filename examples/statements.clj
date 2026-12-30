(ns statements
  (:require [edgar.api :as e]
            [tech.v3.dataset :as ds]))

;;; three :no-output
(e/income "AAPL")
(e/balance "AAPL")
(e/cashflow "AAPL")

;;; long
(-> (e/balance "AAPL")
    (ds/select-columns [:end :line-item :val :form :filed])
    (ds/head 4))

;;; wide
(-> (e/balance "AAPL" :shape :wide)
    (ds/select-columns [:end "Total Assets" "Total Liabilities"
                        "Stockholders Equity"])
    (ds/head 3))

;;; ratios
(-> (e/ratios "AAPL" :shape :wide)
    (ds/select-columns [:end "Gross Margin" "Net Margin" "ROE"])
    (ds/head 3))

;;; ratios-quarterly
(-> (e/ratios "AAPL" :form "10-Q" :shape :wide)
    (ds/select-columns [:end "Gross Margin" "Net Margin" "ROE"])
    (ds/head 5))

;;; quarterly
(-> (e/income "AAPL" :form "10-Q")
    (ds/filter-column :line-item #(= "Revenue" %))
    (ds/select-columns [:end :duration-months :val :val-q :val-ltm])
    (ds/head 5))

;;; views :no-output
(e/income "AAPL" :view :as-reported)
(e/income "AAPL" :view :normalized)
(e/income "AAPL" :view :standardized)

;;; derived
(-> (e/cashflow "AAPL" :view :standardized)
    (ds/filter-column :line-item #(= "Free Cash Flow" %))
    (ds/select-columns [:end :line-item :val :method :derived-from])
    (ds/head 2))

;;; bank
(-> (e/income "JPM" :shape :wide)
    (ds/select-columns [:end "Net Interest Income"
                        "Provision for Credit Losses" "Net Income"])
    (ds/head 3))

;;; foreign
(-> (e/income "SAP")
    (ds/filter-column :line-item #{"Revenue" "Net Income"})
    (ds/select-columns [:end :line-item :val :unit :form])
    (ds/head 4))
