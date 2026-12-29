(ns start)

;;; setup
(require '[edgar.api :as e]
         '[tech.v3.dataset :as ds])

(e/init! "Your Name your@email.com")

;;; net-income
(-> (e/income "AAPL" :shape :wide)
    (ds/select-columns [:end "Revenue" "Net Income"])
    (ds/head 3))

;;; lookup
[(e/cik "AAPL") (e/company-name "AAPL") (e/ticker 1652044)]

;;; search
(e/search "apple" :limit 2)

;;; metadata
(-> (e/company-metadata "AAPL")
    (select-keys [:name :sic :sic-description :fiscal-year-end]))
