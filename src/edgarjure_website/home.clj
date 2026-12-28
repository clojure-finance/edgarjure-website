(ns edgarjure-website.home
  "The home page."
  (:require [edgarjure-website.config :as config]
            [edgarjure-website.layout :as layout]))

(def ^:private install
  (str "{:deps {com.github.clojure-finance/edgarjure {:mvn/version \""
       config/version "\"}}}"))

(def ^:private example
  "Code and output from the README of edgarjure."
  "(require '[edgar.api :as e]
         '[tech.v3.dataset :as ds])

;; The SEC asks every client to identify itself
(e/init! \"Your Name your@email.com\")

(-> (e/income \"AAPL\" :shape :wide)
    (ds/select-columns [:end \"Net Income\"])
    (ds/head 3))
;=> | :end       | Net Income   |
;   | 2025-09-27 | 112010000000 |
;   | 2024-09-28 |  93736000000 |
;   | 2023-09-30 |  96995000000 |")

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
      (layout/code install)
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
      [:p "The " [:a {:href (str config/repo-url "#readme")} "README"]
       " has the full tour, and " [:a {:href config/cljdoc-url} "cljdoc"]
       " the API reference."]])}))
