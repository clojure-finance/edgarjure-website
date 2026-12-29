(ns edgarjure-website.guide.compustat
  (:require [clojure.string :as str]
            [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.layout :refer [code example]]
            [edgarjure-website.snippets :as snippets]))

(def ^:private meanings
  {"CEQ" "Common equity"
   "TEQ" "Total equity, noncontrolling interests included"
   "SEQ" "Stockholders' equity of the parent"
   "RE" "Retained earnings, accumulated other comprehensive income included"
   "MIBN" "Noncontrolling interests, nonredeemable"
   "MIBT" "Noncontrolling interests, total"
   "MIB" "Noncontrolling interests, redeemable"
   "Revenue" "Total revenue"
   "XRD" "Research and development"
   "DLTT" "Long-term debt, leases included"
   "DLC" "Debt in current liabilities, leases included"
   "CHE" "Cash and short-term investments"
   "DP" "Depreciation and amortization"
   "RECT" "Receivables"
   "XOPR" "Operating expenses, total"
   "PSTK" "Preferred stock"
   "COGS" "Cost of goods sold"
   "XSGA" "Selling, general and administrative expenses"
   "Gross Profit" "Revenue less cost of goods sold"
   "OIBDP" "Operating income before depreciation"
   "OIADP" "Operating income after depreciation"
   "Special Items" "Unusual or nonrecurring items"})

(def rates
  "The recorded match rates, best first: item, meaning, percent, and the
  numbers of company-years in total and without a value."
  (for [[item rate n no-value] (get-in (snippets/snippet "compustat" "rates") [:output :rows])
        :let [short-name (str/replace item " (Compustat)" "")]]
    {:item short-name
     :meaning (or (meanings short-name)
                  (throw (ex-info (str "No meaning for " short-name) {})))
     :percent (Math/round (* 100 (parse-double rate)))
     :n (parse-long (str/replace n "," ""))
     :no-value (parse-long (str/replace no-value "," ""))}))

(def ^:private rates-table
  [:div.output.rates {:tabindex 0 :role "group" :aria-label "Match rates"}
   [:table {:data-sortable true}
    [:thead
     [:tr [:th {:scope "col"} "Item"]
      [:th {:scope "col" :aria-sort "descending"} "Match rate"]
      [:th.number {:scope "col"} "Company-years"]
      [:th.number {:scope "col"} "Without a value"]]]
    [:tbody
     (for [{:keys [item meaning percent n no-value]} rates]
       [:tr
        [:th {:scope "row" :data-value item} item [:span meaning]]
        [:td {:data-value percent}
         [:span.rate [:span.track [:span {:style (str "width:" percent "%")}]] percent "%"]]
        [:td.number {:data-value n} (format "%,d" n)]
        [:td.number {:data-value no-value} (format "%,d" no-value)]])]]])

(def topic
  {:slug "compustat"
   :title "Accuracy against Compustat"
   :description "How often edgarjure's Compustat view agrees with licensed Compustat data: match rates for 22 items, the weak ones included."
   :summary "How often the Compustat view agrees with the licensed data, item by item, the weak ones included."
   :lead (list "The view " [:code ":compustat"] " approximates Compustat's items from public filings. "
               "This is how often it gets the same number.")
   :sections
   [["match-rates" "Match rates by item"
     (list
      [:p "A value matches when it is within 1% of Compustat's. Equity and revenue are close. "
       "Operating expenses and what is computed from them mostly are not."]
      rates-table
      [:p "A company-year for which edgarjure has no value counts as a miss. The library has these numbers too:"]
      (code (:code (snippets/snippet "compustat" "rates"))))]
    ["method" "How this was measured"
     [:ul
      [:li "The sample is 484 randomly drawn US companies with assets of at least $1 billion, "
       "without financial companies and utilities, and periods that end from 2009 to 2026."]
      [:li "Each annual value in a licensed Compustat extract is compared with the value first "
       "reported in a 10-K."]
      [:li "The rules were written with a part of these companies in view, so expect somewhat lower "
       "rates on others."]
      [:li "Measured on 27 December 2026. The "
       [:a {:href (str config/repo-url "#validation-against-compustat")} "README"]
       " has earlier samples and results on companies the rules had not seen."]]]
    ["why" "Why some items are far off"
     (list
      [:p "Compustat's analysts read the notes to the financial statements and move expenses between "
       "items by hand. They may, for example, take depreciation out of cost of goods sold. The structured data "
       "edgarjure reads often lacks the split, so " [:code "COGS"] ", " [:code "XSGA"]
       " and operating income differ."]
      [:p "Do not use the weak items as a replacement for Compustat's. For margins and returns there are "
       [:a {:href (url "/guide/statements/#ratios")} "ratios"]
       ", which name each figure they are made of."])]
    ["in-your-data" "The rate beside each value"
     (list
      [:p "Rows that the view adds have a " [:code ":match-rate"] " where one was measured. It is that of the rule that gave "
       "the value, so it can differ from the rate of the item above."]
      (example "compustat" "rows")
      [:p "To keep the reliable ones, along with the rows that have no rate, such as those the company reported:"]
      (example "compustat" "reliable")
      [:p.small "Compustat is a registered trademark of S&P Global Inc. edgarjure is not affiliated with "
       "or endorsed by S&P Global. The view is an approximation from public filings, not a "
       "substitute for licensed data."])]]})
