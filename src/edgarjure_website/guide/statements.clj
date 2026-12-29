(ns edgarjure-website.guide.statements
  (:require [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.layout :refer [example]]))

(def topic
  {:slug "statements"
   :title "Financial statements"
   :description "Income statement, balance sheet, cash flow and ratios as datasets, with one set of line items for all companies."
   :summary "Income statement, balance sheet, cash flow and ratios. The many tags companies use are mapped to one set of line items."
   :lead "Companies tag the same line item in different ways. edgarjure maps these tags to one set of names, so that “Revenue” is a column you can compare."
   :old-id "statements"
   :sections
   [["three-statements" "The three statements"
     (list
      (example "statements" "three")
      [:p "By default there is one row per line item and period, with the form and the date it was filed."]
      (example "statements" "long")
      [:p "With " [:code ":shape :wide"] " there is one row per period and one column per line item."]
      (example "statements" "wide")
      [:p "When a company restated a figure, you get the latest one. To get what was known "
       "at an earlier date, see " [:a {:href (url "/guide/point-in-time/")} "point-in-time data"] "."])]
    ["quarters" "Quarters and trailing twelve months"
     (list
      [:p "Quarterly reports often give only the year to date. With " [:code ":form \"10-Q\""]
       ", income statement and cash flow also have the single quarter in " [:code ":val-q"]
       " and the last twelve months in " [:code ":val-ltm"] "."]
      (example "statements" "quarterly"))]
    ["ratios" "Ratios"
     (list
      [:p "Fifteen ratios per fiscal year, from margins and returns to leverage."]
      (example "statements" "ratios")
      [:p "Unlike the statements, ratios use the figures first reported in each year's own 10-K, "
       "not later restatements."]
      [:p "Without " [:code ":shape :wide"] ", each row also has the numerator and the denominator, "
       "so you can check a ratio against the filing. "
       [:code "(e/ratio-definitions)"] " says what each one is made of."])]
    ["views" "Four views of the same facts"
     (list
      [:p "Choose how far edgarjure should go in making companies comparable."]
      (example "statements" "views")
      [:dl
       [:dt [:code ":as-reported"]]
       [:dd "The rows as filed, without any mapping."]
       [:dt [:code ":normalized"]]
       [:dd "The default: one set of names, latest figures."]
       [:dt [:code ":standardized"]]
       [:dd "Also fills gaps by arithmetic, such as gross profit from revenue and cost."]
       [:dt [:code ":compustat"]]
       [:dd "Also adds line items that approximate Compustat's definitions."]]
      [:p "Derived rows say so, and name what they were derived from."]
      (example "statements" "derived"))]
    ["compustat" "How close is the Compustat view?"
     (list
      [:p "That depends on the item. The rates below are the share of values within 1% of a "
       "licensed Compustat sample: 484 US companies outside finance and utilities, with "
       "assets of at least $1 billion."]
      (example "statements" "match-rates")
      [:p "Revenue is close. Operating income after depreciation (OIADP) mostly is not, because "
       "Compustat's analysts reclassify expenses by hand. A row the view adds has the match rate "
       "of its rule, where one was measured, in the column " [:code ":match-rate"] ". The "
       [:a {:href (str config/repo-url "#validation-against-compustat")} "README"]
       " has all items and the method."]
      [:p.small "Compustat is a registered trademark of S&P Global Inc. edgarjure is not affiliated with "
       "or endorsed by S&P Global. The view is an approximation from public filings, not a "
       "substitute for licensed data."])]
    ["industries" "Banks, insurers and REITs"
     (list
      [:p "These industries have line items of their own. edgarjure recognizes them by the "
       "company's industry code."]
      (example "statements" "bank"))]]})
