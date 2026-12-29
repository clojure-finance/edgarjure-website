(ns edgarjure-website.home
  "The home page."
  (:require [edgarjure-website.as-of :as as-of]
            [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.guide :as guide]
            [edgarjure-website.guide.study :as study]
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
       [:p "One entry in " [:code "deps.edn"] ". Needs Clojure 1.12 and Java 21 or newer."]]
      (layout/code config/install)]
     [:section.split
      [:div
       [:h2 "From ticker to dataset"]
       [:p "Apple's revenue and net income for the last three years. Statements, facts and panels are "
        [:code "tech.ml.dataset"] " datasets, so you can filter, join and model them right away."]]
      [:div
       (layout/example "start" "setup")
       (layout/example "start" "net-income")]]
     [:section.split
      [:div
       [:h2 "From question to result"]
       [:p "Do companies with high margins keep them? Partly: the order of the groups holds after ten "
        "years, but Intel fell to a loss and Nvidia rose to 60%."]
       [:p "The sample is from 2015 and includes companies that have disappeared since, and each margin is the one known at the time."]
       [:p [:a {:href (url (guide/path study/topic))} "See the whole study"]]]
      study/chart]
     [:section
      [:h2 "What it does"]
      [:ul.features
       (for [{:keys [title summary] :as topic} guide/topics]
         [:li
          [:h3 [:a {:href (url (guide/path topic))} title]]
          [:p summary]])]])}))
