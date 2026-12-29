(ns edgarjure-website.guide.ownership
  (:require [edgarjure-website.layout :refer [example]]))

(def topic
  {:slug "ownership"
   :title "Ownership"
   :description "Insider trades, 13F holdings, fund portfolios and 13D/13G stakes from SEC filings, as Clojure data."
   :summary "Insider trades, 13D/13G stakes, 13F holdings and fund portfolios as maps and datasets."
   :lead (list "Who owns a company, and who is buying or selling? " [:code "e/obj"]
               " turns the forms that tell into data.")
   :old-id "ownership"
   :sections
   [["insiders" "Insider trades"
     (list
      [:p "Directors, officers and large owners report their trades on Form 4. The latest one for Apple:"]
      (example "ownership" "insiders")
      [:p "Code " [:code "\"S\""] " is a sale and " [:code "\"D\""] " means disposed of. The map also has "
       [:code ":issuer"] " and " [:code ":reporting-owner"]
       ". Forms 3 (first holdings) and 5 (annual statement) have the same shape."])]
    ["institutions" "Institutional holdings"
     (list
      [:p "Large investment managers list their US stock holdings every quarter on Form 13F. "
       "Berkshire Hathaway's largest entries, in dollars:"]
      (example "ownership" "institutions")
      [:p "A stock can stand on several rows, so add them up by "
       [:code ":cusip"] " for the total position. The rest of the report is in the same map."]
      (example "ownership" "institutions-keys")
      [:p "Holdings are available from mid-2013. Values are as filed: in thousands of dollars before 2023, in dollars since."])]
    ["funds" "Fund portfolios"
     (list
      [:p "Mutual funds and ETFs report their portfolio on Form NPORT-P, with a row for every position. "
       "The largest ones of the Vanguard 500 Index Fund (VOO), in dollars and in percent of net assets:"]
      (example "ownership" "fund")
      [:p "The map also has the fund's assets, monthly returns and flows."]
      (example "ownership" "fund-keys")
      [:p [:code "e/fund-filings"] " finds the filings of one fund. " [:code "e/filings"]
       " would mix them with those of the other funds in the same trust. "
       "Portfolios are available from 2019, for the last month of each fiscal quarter."])]
    ["stakes" "Stakes above 5%"
     (list
      [:p "Whoever owns more than 5% of a class of shares files Schedule 13D or 13G."]
      (example "ownership" "stakes")
      [:p "These are read as data when filed since December 2024. Earlier ones come back as raw HTML."])]]})
