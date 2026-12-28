(ns edgarjure-website.home
  "The home page."
  (:require [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.layout :as layout]))

(def ^:private example
  "The example in the README of edgarjure, with the output of a real run."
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
  [["Financial statements"
    "Income statement, balance sheet and cash flow, with the many XBRL tags companies use mapped to one set of line items."]
   ["No look-ahead bias"
    "With :as-of, statements and panels contain only what had been filed by a given date."]
   ["The text of filings"
    "Filings as HTML or plain text, and single sections such as Risk Factors or MD&A."]
   ["Ownership"
    "Insider trades, 13D/13G stakes and 13F holdings as maps and datasets."]])

(defn page []
  (layout/page
   {:title "edgarjure: SEC EDGAR for Clojure"
    :description "A Clojure library for SEC EDGAR: filings, financials, and XBRL data, ready for research."
    :path "/"
    :body
    (list
     [:section.intro
      [:h1 "SEC filings and financials, as Clojure data"]
      [:p.lead "edgarjure reads the SEC's public EDGAR system: company filings, "
       "financial statements and XBRL facts, returned as datasets ready for "
       "research. No API key, no paid service."]]
     [:section
      [:h2 "Install"]
      (layout/code config/install)
      [:p "Needs Clojure 1.12 and Java 21 or newer. Releases are on "
       [:a {:href config/clojars-url} "Clojars"] "."]]
     [:section
      [:h2 "Apple's net income, last three years"]
      (layout/code example)]
     [:section
      [:h2 "What it does"]
      [:dl.features
       (for [[title text] features]
         [:div [:dt title] [:dd text]])]
      [:p "Start with the " [:a {:href (url "/guide/")} "guide"] ". The "
       [:a {:href (str config/repo-url "#readme")} "README"]
       " covers every option, and " [:a {:href config/cljdoc-url} "cljdoc"]
       " has the API reference."]])}))
