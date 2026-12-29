(ns edgarjure-website.guide.companies
  (:require [edgarjure-website.config :refer [url]]
            [edgarjure-website.layout :refer [example]]))

(def topic
  {:slug "companies"
   :title "Many companies"
   :description "Build panels of companies over time, or get one figure for every SEC filer in a single call."
   :summary "One line item for every SEC filer in a single call, or a panel of companies over time."
   :lead "Follow a list of companies over time, or take one figure for every filer at one date."
   :old-id "many-companies"
   :sections
   [["panels" "A panel over time"
     (list
      [:p [:code "e/panel"] " collects the facts, and " [:code "e/pivot"]
       " puts each concept in a column of its own."]
      (example "companies" "panel")
      [:p "Fiscal years end at different dates, so align them before you compare companies."]
      [:p "A company whose data cannot be read is left out with a warning. The metadata lists all of them."]
      (example "companies" "failed"))]
    ["cross-sections" "Every filer at one date"
     (list
      [:p "A frame has one concept for all companies that reported it. The largest come first. Here: total assets at the end of 2023."]
      (example "companies" "frame")
      [:p [:code "CY2023Q4I"] " is an instant, the end of that quarter. Leave out the "
       [:code "I"] " for a flow over the quarter, and write " [:code "CY2023"] " for one over the year."])]
    ["concepts" "Find the name of a concept"
     (list
      [:p "Panels and frames use the raw XBRL names. " [:code "e/concepts"]
       " lists those a company has reported."]
      (example "companies" "concepts")
      [:p "Companies can change the concept they use, as Apple did here. The "
       [:a {:href (url "/guide/statements/")} "statements"]
       " take care of that; panels of raw concepts do not."])]]})
