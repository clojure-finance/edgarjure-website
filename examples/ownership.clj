(ns ownership
  (:require [edgar.api :as e]
            [tech.v3.dataset :as ds]))

;;; insiders
(def trade (e/obj (e/filing "AAPL" :form "4")))

(->> (:transactions trade)
     (map #(select-keys % [:type :coding :shares :price :acquired-disposed]))
     (take 3))

;;; institutions
(def berkshire (e/obj (e/filing "BRK-A" :form "13F-HR")))

(-> (:holdings berkshire)
    (ds/sort-by-column :value >)
    (ds/select-columns [:name :value :shares])
    (ds/head 5))

;;; institutions-keys
(select-keys berkshire [:period-of-report :table-entry-count :total-value])

;;; fund
(def portfolio
  (e/obj (first (e/fund-filings "VOO" :form "NPORT-P"))))

(-> (:holdings portfolio)
    (ds/sort-by-column :value >)
    (ds/select-columns [:name :value :percent])
    (ds/head 5))

;;; fund-keys
(select-keys portfolio [:period-of-report :net-assets])

;;; stakes
(->> (e/obj (e/filing "AAPL" :form "SCHEDULE 13G"))
     :reporting-persons
     (map #(select-keys % [:name :aggregate-owned :percent-of-class])))
