(ns edgarjure-website.guide.start
  "Get started: from an empty project to a first dataset. `guide.clj` adds
  the list of topics."
  (:require [edgarjure-website.config :as config]
            [edgarjure-website.layout :as layout :refer [example]]))

(def topic
  {:slug nil
   :title "Get started"
   :description "Install edgarjure, identify yourself to the SEC, and load a first dataset."
   :lead "From an empty project to a company's financials in three steps."
   :sections
   [["setup" "Setup"
     (list
      [:p "Add edgarjure to " [:code "deps.edn"] ". It needs Clojure 1.12 and Java 21 or newer."]
      (layout/code config/install)
      [:p "Then load it and tell the SEC who you are. The SEC asks every client for a "
       "name and an email address; there is no key and no registration."]
      (example "start" "setup")
      [:p "The other examples in this guide assume these lines."])]
    ["first-dataset" "A first dataset"
     (list
      [:p "Ask for a company's income statement and keep what you need."]
      (example "start" "net-income")
      [:p "The result is a " [:a {:href "https://github.com/techascent/tech.ml.dataset"}
                              "tech.ml.dataset"]
       ", Clojure's counterpart of a data frame. Line items are columns named by strings; "
       "everything else is a keyword."])]
    ["companies" "Find a company"
     (list
      [:p "Functions that take a company accept its ticker or its CIK, the SEC's company number."]
      (example "start" "lookup")
      [:p "Search by name when you know neither."]
      (example "start" "search")
      [:p "The SEC also has the industry code and the end of the fiscal year, among other details."]
      (example "start" "metadata"))]]})
