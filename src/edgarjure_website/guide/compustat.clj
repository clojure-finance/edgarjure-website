(ns edgarjure-website.guide.compustat
  "Match rates of the `:compustat` view. Wording: name Compustat only where
  the comparison needs it, never in a title or description (they become meta
  tags; the tests check this), make no claims about how S&P Global works, and
  do not present the view as a replacement."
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
  {:slug "match-rates"
   :title "Match rates"
   :description "How often values that edgarjure computes from public SEC filings agree with a licensed commercial dataset: rates for 22 items, the weak ones included."
   :summary "How often values computed from public filings agree with a licensed commercial dataset, item by item."
   :lead (list "The view " [:code ":compustat"] " is edgarjure's own approximation of some widely used items, "
               "computed only from public SEC filings. This page says how far to trust it.")
   :sections
   [["items" "Rates by item"
     (list
      [:p "edgarjure is not affiliated with, sponsored or endorsed by S&P Global, the owner of Compustat®. "
       "The view is not Compustat data and no substitute for it. This page has aggregate rates only."]
      [:p "A value matches when it is within 1% of the one in a licensed Compustat extract. Equity and "
       "revenue mostly match. Operating expenses and what is computed from them mostly do not."]
      rates-table
      [:p "A company-year for which edgarjure has no value counts as a miss. The library has these numbers too:"]
      (code (:code (snippets/snippet "compustat" "rates"))))]
    ["method" "How this was measured"
     [:ul
      [:li "The sample is 484 randomly drawn US companies with assets of at least $1 billion, "
       "without financial companies and utilities, and periods that end from 2009 to 2026."]
      [:li "Each annual value in the extract is compared with the one edgarjure computes from what was first "
       "reported in a 10-K."]
      [:li "The rules were written with a part of these companies in view, so expect somewhat lower "
       "rates on others."]
      [:li "Measured on 27 December 2026. The "
       [:a {:href (str config/repo-url "#validation-against-compustat")} "README"]
       " has earlier samples and results on companies the rules had not seen."]]]
    ["why" "Why some items differ"
     (list
      [:p "edgarjure applies fixed rules to the tagged figures in a filing. A commercial dataset has "
       "definitions of its own and can draw on more than these tags, such as the notes. The difference shows "
       "most where one expense can be classified in several ways, as in " [:code "COGS"] ", " [:code "XSGA"]
       " and operating income."]
      [:p "A difference does not mean that either value is wrong. If your work needs Compustat's values, "
       "use Compustat. For margins and returns there are "
       [:a {:href (url "/guide/statements/#ratios")} "ratios"]
       ", which name each figure they are made of."])]
    ["in-your-data" "The rate beside each value"
     (list
      [:p "Rows that the view adds have a " [:code ":match-rate"] " where one was measured. It is that of the rule that gave "
       "the value, so it can differ from the rate of the item above."]
      (example "compustat" "rows")
      [:p "To keep the reliable ones, along with the rows that have no rate, such as those the company reported:"]
      (example "compustat" "reliable"))]]})
