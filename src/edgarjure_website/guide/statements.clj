(ns edgarjure-website.guide.statements
  (:require [edgarjure-website.config :refer [url]]
            [edgarjure-website.layout :refer [example]]))

(def topic
  {:slug "statements"
   :title "Financial statements"
   :description "Income statement, balance sheet, cash flow and ratios as datasets, with one set of line items for all companies, foreign ones included."
   :summary "Income statement, balance sheet, cash flow and ratios, also for foreign companies. The many tags companies use are mapped to one set of line items."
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
      [:p "Fifteen ratios, from margins and returns to leverage, per fiscal year or per quarter."]
      (example "statements" "ratios")
      [:p "Unlike the statements, the ratios of a fiscal year use the figures first reported in its own 10-K, "
       "not later restatements."]
      [:p "With " [:code ":form \"10-Q\""] " there is a row for every quarter, with income and cash flows "
       "over the last twelve months. The quarters between two fiscal year ends use the latest version of each figure; "
       "for what was known on a day, add " [:code ":as-of"] "."]
      (example "statements" "ratios-quarterly")
      [:p "Without " [:code ":shape :wide"] ", each row also has the numerator and the denominator, "
       "so you can check a ratio against the filing. "
       [:code "(e/ratio-definitions)"] " says what each one is made of."])]
    ["views" "Views of the same facts"
     (list
      [:p "Choose how far edgarjure should go in making companies comparable."]
      (example "statements" "views")
      [:dl
       [:dt [:code ":as-reported"]]
       [:dd "The rows as filed, without any mapping."]
       [:dt [:code ":normalized"]]
       [:dd "The default: one set of names, latest figures."]
       [:dt [:code ":standardized"]]
       [:dd "Also fills gaps by arithmetic, such as gross profit from revenue and cost."]]
      [:p "A fourth view, " [:code ":reclassified"] ", also adds line items that put companies on one footing, "
       "such as " [:code "\"SG&A (Reclassified)\""] ". They are approximations, computed from public filings."]
      [:p "Derived rows say so, and name what they were derived from."]
      (example "statements" "derived"))]
    ["industries" "Banks, insurers and REITs"
     (list
      [:p "These industries have line items of their own. edgarjure recognizes them by the "
       "company's industry code."]
      (example "statements" "bank"))]
    ["foreign" "Foreign companies"
     (list
      [:p "A foreign company files its annual report on Form 20-F, a Canadian one on Form 40-F, and "
       "interim reports on Form 6-K. The statements and ratios read these like a 10-K and a 10-Q, "
       "so the call stays the same. Values are in the currency the company reports in, which "
       [:code ":unit"] " names."]
      (example "statements" "foreign")
      [:p "Many of these companies report under IFRS, the international accounting standard, with tags "
       "of its own. They are mapped to the same line items, so " [:code "\"Revenue\""] " or "
       [:code "\"Total Assets\""] " mean the same for all. A few line items exist only under IFRS, "
       "such as " [:code "\"Finance Income\""] " and " [:code "\"Total Borrowings\""] "."]
      [:p "Some companies add a translation of the latest year into US dollars. It is a row of its own, "
       "and with " [:code ":shape :wide"] " a column " [:code "\"Revenue (USD)\""] " beside "
       [:code "\"Revenue\""] "."]
      [:p "Tagging the figures of a Form 6-K is voluntary, so " [:code ":form \"10-Q\""]
       " gives nothing for many foreign companies. Those that tag only half-years have no single "
       "quarters and no last twelve months."])]]})
