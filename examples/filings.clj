(ns filings
  (:require [edgar.api :as e]
            [tech.v3.dataset :as ds]))

;;; list
(-> (e/filings-dataset "AAPL" :form "10-K")
    (ds/select-columns [:form :filingDate :reportDate :accessionNumber])
    (ds/head 3))

;;; one :no-output
(def f (e/filing "AAPL" :form "10-K"))         ; the latest
(e/filing "AAPL" :form "10-K" :n 2)            ; two before that
(e/filing-by-accession "0000320193-23-000106") ; always the same one

;;; item
(def risks (e/item f "1A"))

{:title (:title risks)
 :words (count (clojure.string/split (:text risks) #"\s+"))}

;;; items
(-> (e/items (e/filing "AAPL" :form "10-Q") :only #{"I-2" "II-1A"})
    (update-vals :title))

;;; text :no-output
(e/text f)
(e/html f)

;;; tables
;; The first table with a row for the iPhone
(->> (e/tables f)
     (filter #(some #{"iPhone"} (get % "col_0")))
     first)

;;; facts
(def revenue "RevenueFromContractWithCustomerExcludingAssessedTax")

(-> (e/filing-facts f :concept revenue :axis "ProductOrServiceAxis")
    (ds/unique-by-column :dimensions) ; the latest year of each
    (ds/select-columns [:dimensions :val]))

;;; pay
(-> (e/exec-comp (e/filing "AAPL" :form "DEF 14A"))
    (ds/select-columns [:name :year :salary :stock-awards :total])
    (ds/head 4))

;;; pay-vs-performance
(-> (e/pay-vs-performance (e/filing "AAPL" :form "DEF 14A"))
    (ds/select-columns [:end :peo :peo-total :peo-actually-paid
                        :tsr :peer-tsr]))

;;; exhibits
(->> (e/exhibits f)
     (map #(select-keys % [:type :name]))
     (take 4))

;;; exhibit :no-output
(def ex (e/exhibit f "EX-21.1"))
(e/filing-document f (:name ex))

;;; search
(->> (e/search-filings "\"climate risk\"" :forms ["10-K"]
                       :start-date "2024-01-01" :end-date "2024-01-31")
     (map #(select-keys % [:companyName :filingDate]))
     (take 3))

;;; daily
(count (e/daily-filings "2026-03-10" :form "8-K"))

;;; quarterly
(->> (e/quarterly-index 2025 4 :form "10-K")
     (map #(select-keys % [:company-name :date-filed]))
     (take 3))
