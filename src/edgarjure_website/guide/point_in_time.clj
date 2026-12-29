(ns edgarjure-website.guide.point-in-time
  (:require [edgarjure-website.as-of :as as-of]
            [edgarjure-website.layout :refer [example]]))

(def topic
  {:slug "point-in-time"
   :title "Point-in-time data"
   :description "Use :as-of to see only what had been filed by a given date, without look-ahead bias."
   :summary (list "With " [:code ":as-of"] ", statements and panels contain only what had been filed by a given date: no look-ahead bias.")
   :lead (list "A backtest must not know the future. " [:code ":as-of"]
               " leaves out everything filed after a date, later restatements included.")
   :old-id "as-of"
   :sections
   [["restatement" "What a restatement does"
     (list
      [:p "In January 2010 Apple restated three years of results under new accounting rules. "
       "Move the date to see what the filings said at the time."]
      (as-of/demo)
      [:p "The same in code, before the restatement:"]
      (example "point_in_time" "before")
      [:p "And after it:"]
      (example "point_in_time" "after"))]
    ["where" "Where it works"
     (list
      [:p "Statements, ratios and panels all take " [:code ":as-of"] ", statements in every view."]
      (example "point_in_time" "everywhere")
      [:p "Raw facts do not. They have the filing date in " [:code ":filed"] ", so filter on that."]
      (example "point_in_time" "facts"))]
    ["caveats" "What to watch for"
     [:ul
      [:li "The date is that of the SEC filing. Earnings are often announced earlier, so an "
       "event study with a tight window needs the announcement date from elsewhere."]
      [:li "A new accounting standard can change how a figure is measured from one year to the next. "
       [:code ":as-of"] " does not undo that."]]]]})
