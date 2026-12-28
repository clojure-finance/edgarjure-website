(ns edgarjure-website.guide
  "The guide: setup and the most common tasks, on one page. The outputs are
  from real runs of the release in `config/version`."
  (:require [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.layout :as layout]))

(def ^:private setup
  "(require '[edgar.api :as e]
         '[tech.v3.dataset :as ds])

(e/init! \"Your Name your@email.com\")")

(def ^:private companies
  "(e/cik \"AAPL\")           ;=> \"0000320193\"
(e/company-name \"AAPL\")  ;=> \"Apple Inc.\"
(e/search \"apple\" :limit 2)
;=> [{:cik \"0000320193\" :name \"Apple Inc.\" :tickers [\"AAPL\"]}
;    {:cik \"0001418121\" :name \"Apple Hospitality REIT, Inc.\" :tickers [\"APLE\"]}]")

(def ^:private statements
  "(e/income   \"AAPL\")               ; one row per line item and period
(e/balance  \"AAPL\" :shape :wide)  ; one row per fiscal year
(e/cashflow \"AAPL\" :form \"10-Q\")  ; adds quarterly and 12-month values

(-> (e/ratios \"AAPL\" :shape :wide)
    (ds/select-columns [:end \"Gross Margin\" \"Net Margin\" \"ROE\"])
    (ds/head 3))
;=> |       :end | Gross Margin | Net Margin |        ROE |
;   |------------|-------------:|-----------:|-----------:|
;   | 2026-09-26 |   0.48785592 | 0.27603512 | 1.42256735 |
;   | 2025-09-27 |   0.46905164 | 0.26915064 | 1.71422450 |
;   | 2024-09-28 |   0.46206350 | 0.23971256 | 1.57412508 |")

(def ^:private as-of
  "(-> (e/income \"AAPL\" :as-of \"2022-01-01\" :shape :wide)
    (ds/select-columns [:end \"Revenue\" \"Net Income\"])
    (ds/head 2))
;=> |       :end |      Revenue |  Net Income |
;   |------------|-------------:|------------:|
;   | 2021-09-25 | 3.658170E+11 | 9.46800E+10 |
;   | 2020-09-26 | 2.745150E+11 | 5.74110E+10 |")

(def ^:private many-companies
  ";; Several companies over time, one column per XBRL concept
(-> (e/panel [\"AAPL\" \"MSFT\"] :concept [\"Assets\" \"NetIncomeLoss\"] :form \"10-K\")
    e/pivot)

;; Every filer at one date: total assets at the end of 2023
(-> (e/frame \"Assets\" \"CY2023Q4I\")
    (ds/sort-by-column :val >)
    (ds/select-columns [:entityName :val])
    (ds/head 3))
;=> |                                      :entityName |          :val |
;   |--------------------------------------------------|--------------:|
;   | FEDERAL NATIONAL MORTGAGE ASSOCIATION FANNIE MAE | 4325437000000 |
;   |                              JPMorgan Chase & Co | 3875393000000 |
;   |           Federal Home Loan Mortgage Corporation | 3280976000000 |")

(def ^:private filings
  "(e/filings \"AAPL\" :form \"10-K\" :limit 5)  ; the last five annual reports
(def f (e/filing \"AAPL\" :form \"10-K\"))   ; the latest one

(e/text f)       ; the whole filing as plain text
(e/item f \"1A\")  ; Risk Factors, as a map with :title and :text
(e/item f \"7\")   ; Management's Discussion and Analysis
(e/tables f)     ; its tables, as datasets

;; Full-text search, filings since 2001
(e/search-filings \"climate risk\" :forms [\"10-K\"] :start-date \"2024-01-01\")")

(def ^:private ownership
  ";; The latest insider trade report
(e/obj (e/filing \"AAPL\" :form \"4\"))
;=> a map with :issuer, :reporting-owner, :transactions, ...

;; Berkshire Hathaway's reported stock holdings
(:holdings (e/obj (e/filing \"BRK-A\" :form \"13F-HR\")))
;=> a dataset with :name, :cusip, :value, :shares, ...")

(def ^:private download
  "(require '[edgar.download :as download])

(download/download-filings! \"AAPL\" \"/data/filings\" :form \"10-K\" :limit 5)
(download/download-batch! [\"AAPL\" \"MSFT\" \"GOOG\"] \"/data/filings\"
                          :form \"10-K\" :limit 3 :skip-existing? true)")

(def ^:private sections
  "Id, heading and content of each section."
  [["setup" "Setup"
    (list
     [:p "Add edgarjure to " [:code "deps.edn"] ". It needs Clojure 1.12 and Java 21 or newer."]
     (layout/code config/install)
     [:p "Then load it and tell the SEC who you are. The SEC asks every client for a "
      "name and an email address; there is no key and no registration."]
     (layout/code setup)
     [:p "Requests are kept below the SEC's limit of 10 per second, and "
      "answers are cached in memory."])]
   ["companies" "Find a company"
    (list
     [:p "Functions that take a company accept its ticker or its CIK, the SEC's company number."]
     (layout/code companies))]
   ["statements" "Financial statements and ratios"
    (list
     [:p "Companies tag the same line item in different ways. The statements map these "
      "tags to one set of names, and use the latest figures when a company restated them."]
     (layout/code statements)
     [:p "Add " [:code ":view :standardized"] " to fill gaps by arithmetic, such as gross "
      "profit from revenue and cost. Banks, insurers and REITs get line items of their own."])]
   ["as-of" "Data as it was known on a date"
    (list
     [:p "For backtests and event studies, " [:code ":as-of"] " leaves out everything filed "
      "after the given date, later restatements included."]
     (layout/code as-of)
     [:p "The " [:a {:href (url "/")} "home page"] " shows the effect of a restatement on "
      "Apple's figures. "
      "The date is that of the SEC filing. Earnings are often announced earlier."])]
   ["many-companies" "Many companies at once"
    (list
     (layout/code many-companies)
     [:p "These two use the raw XBRL concept names. "
      [:code "(e/concepts \"AAPL\")"] " lists those a company reports."])]
   ["filings" "Read filings"
    (list
     (layout/code filings)
     [:p "Items have the numbers of the form: in a 10-Q, " [:code "\"I-2\""]
      " is the MD&A; in an 8-K, " [:code "\"2.02\""] " is the results of operations."])]
   ["ownership" "Insiders and institutions"
    (list
     (layout/code ownership)
     [:p "Forms 3, 4 and 5 and 13F-HR are supported (13F from mid-2013), as are Schedules "
      "13D and 13G filed since December 2024."])]
   ["download" "Download in bulk"
    (list
     (layout/code download)
     [:p "Each filing gets a result with a " [:code ":status"] " of "
      [:code ":ok"] ", " [:code ":skipped"] " or " [:code ":error"]
      "; a batch returns them in a map by company."])]])

(defn page []
  (layout/page
   {:title "Guide · edgarjure"
    :description "How to use edgarjure: setup, financial statements, point-in-time data, filings, ownership and bulk downloads."
    :path "/guide/"
    :body
    [:div.guide
     [:nav.contents {:aria-label "On this page"}
      [:ul
       (for [[id heading] sections]
         [:li [:a {:href (str "#" id)} heading]])]]
     [:div.text
      [:section.intro
       [:h1 "Guide"]
       [:p.lead "The most common tasks, each with code to paste into a REPL."]]
      (for [[id heading content] sections]
        [:section {:id id}
         [:h2 [:a {:href (str "#" id)} heading]]
         content])
      [:section
       [:h2 "More"]
       [:p "The " [:a {:href (str config/repo-url "#readme")} "README"]
        " covers every option and known limitation, and "
        [:a {:href config/cljdoc-url} "cljdoc"] " has the API reference. "
        "Questions and bug reports are welcome on "
        [:a {:href (str config/repo-url "/issues")} "GitHub"] "."]]]]}))
