(ns edgarjure-website.guide.filings
  (:require [edgarjure-website.layout :refer [example]]))

(def topic
  {:slug "filings"
   :title "Filings and their text"
   :description "Find SEC filings and read them: full text, single sections such as Risk Factors, tables, executive pay and exhibits."
   :summary "Filings as HTML or plain text, single sections such as Risk Factors, tables as datasets, and executive pay."
   :lead "Find a filing, then take from it what you need: a section, a table, an exhibit or the whole text."
   :old-id "filings"
   :sections
   [["find" "A company's filings"
     (list
      (example "filings" "list")
      [:p "To read a filing, get it by form or by its accession number. Use the number when "
       "a result has to be reproducible."]
      (example "filings" "one")
      [:p "Amendments are left out unless you add " [:code ":include-amends? true"] "."])]
    ["sections" "Single sections"
     (list
      [:p "Items have the numbers of the form. In a 10-K, " [:code "\"1A\""] " is Risk Factors and "
       [:code "\"7\""] " is Management's Discussion and Analysis."]
      (example "filings" "item")
      [:p "A 10-Q has two parts, so its numbers begin with the part. An 8-K numbers events: "
       [:code "\"2.02\""] " is results of operations."]
      (example "filings" "items")
      [:p "Some companies place a section elsewhere, for instance in the annual report. The item then has "
       [:code ":refers-to"] ", and its text is only the reference."])]
    ["whole-text" "The whole document"
     (list
      [:p "As plain text or as the original HTML."]
      (example "filings" "text"))]
    ["tables" "Tables"
     (list
      [:p "Every data table becomes a dataset, with numbers as numbers. Apple's sales by product, in millions of dollars:"]
      (example "filings" "tables"))]
    ["pay" "Executive pay"
     (list
      [:p "A proxy statement, form DEF 14A, says what the top executives earned. " [:code "e/exec-comp"]
       " reads its Summary Compensation Table, with one row per person and fiscal year, in dollars:"]
      (example "filings" "pay")
      [:p "The other columns have the position, bonus, options and the remaining parts of the total. "
       "Every company lays out this table in its own way, so " [:code ":adds-up?"]
       " says whether the parts sum to the total. Proxy statements have this table since 2007."])]
    ["exhibits" "Exhibits"
     (list
      [:p "Contracts, lists of subsidiaries and press releases are attached as exhibits."]
      (example "filings" "exhibits")
      [:p "Fetch one by its type. " [:code "EX-21.1"] " is the list of subsidiaries."]
      (example "filings" "exhibit"))]
    ["search" "Search all filings"
     (list
      [:p "Full-text search covers filings since 2001."]
      (example "filings" "search"))]
    ["indexes" "Everything filed on a day or in a quarter"
     (list
      [:p "The daily index has every filing of a date. This is how many 8-Ks came in on one day:"]
      (example "filings" "daily")
      [:p "The quarterly index goes back to 1993."]
      (example "filings" "quarterly"))]]})
