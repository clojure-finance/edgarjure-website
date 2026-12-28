(ns edgarjure-website.home
  "The home page."
  (:require [edgarjure-website.as-of :as as-of]
            [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.layout :as layout]))

(def ^:private example
  "As in the README of edgarjure, with the output of a real run."
  "(require '[edgar.api :as e]
         '[tech.v3.dataset :as ds])

;; The SEC asks every client to identify itself
(e/init! \"Your Name your@email.com\")

(-> (e/income \"AAPL\" :shape :wide)
    (ds/select-columns [:end \"Net Income\"])
    (ds/head 3))
;=> |       :end |   Net Income |
;   |------------|-------------:|
;   | 2026-09-26 | 1.321750E+11 |
;   | 2025-09-27 | 1.120100E+11 |
;   | 2024-09-28 | 9.373600E+10 |")

(def ^:private features
  "Heading, text, and the guide's section on it."
  [["Financial statements"
    "Income statement, balance sheet, cash flow and ratios. The many tags companies use are mapped to one set of line items."
    "statements"]
   ["No look-ahead bias"
    (list "With " [:code ":as-of"] ", statements and panels contain only what had been filed by a given date.")
    "as-of"]
   ["Whole markets at once"
    "One line item for every SEC filer in a single call, or a panel of companies over time."
    "many-companies"]
   ["The text of filings"
    "Filings as HTML or plain text, single sections such as Risk Factors, and tables as datasets."
    "filings"]
   ["Ownership"
    "Insider trades, 13D/13G stakes and 13F holdings as maps and datasets."
    "ownership"]
   ["Bulk downloads"
    "Years of filings for a list of companies, within the SEC's rate limit."
    "download"]])

(defn page []
  (layout/page
   {:title "edgarjure: SEC EDGAR for Clojure"
    :description "A Clojure library for SEC EDGAR: filings, financials, and XBRL data, ready for research."
    :path "/"
    :body
    (list
     [:section.hero
      [:div
       [:h1 "SEC filings and financials, as Clojure data"]
       [:p.lead "edgarjure reads the SEC's public EDGAR system: company filings, "
        "financial statements and XBRL facts, returned as datasets ready for "
        "research. No API key, no paid service."]
       [:p.actions
        [:a.button {:href (url "/guide/")} "Get started"]
        [:a.button.quiet {:href config/repo-url} "View on GitHub"]]]
      (as-of/demo)]
     [:section.split
      [:div
       [:h2 "Install"]
       [:p "One line in " [:code "deps.edn"] ". Needs Clojure 1.12 and Java 21 or newer."]]
      (layout/code config/install)]
     [:section.split
      [:div
       [:h2 "From ticker to dataset"]
       [:p "Apple's net income for the last three years. Statements, facts and panels are "
        [:code "tech.ml.dataset"] " datasets, so you can filter, join and model them right away."]]
      (layout/code example)]
     [:section
      [:h2 "What it does"]
      [:ul.features
       (for [[title text section] features]
         [:li
          [:h3 [:a {:href (url (str "/guide/#" section))} title]]
          [:p text]])]])}))
