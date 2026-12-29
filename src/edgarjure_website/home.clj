(ns edgarjure-website.home
  "The home page."
  (:require [edgarjure-website.as-of :as as-of]
            [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.guide :as guide]
            [edgarjure-website.layout :as layout]))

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
       [:p "Apple's revenue and net income for the last three years. Statements, facts and panels are "
        [:code "tech.ml.dataset"] " datasets, so you can filter, join and model them right away."]]
      [:div
       (layout/example "start" "setup")
       (layout/example "start" "net-income")]]
     [:section
      [:h2 "What it does"]
      [:ul.features
       (for [{:keys [title summary] :as topic} guide/topics]
         [:li
          [:h3 [:a {:href (url (guide/path topic))} title]]
          [:p summary]])]])}))
