(ns edgarjure-website.guide.reference
  "The functions and their options. Names, arguments and defaults come from
  the library, as recorded by `bb record`; the descriptions are here. The
  tests check that every function and every option has one."
  (:require [clojure.string :as str]
            [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.snippets :as snippets]))

(def ^:private options
  "What an option means, unless the function says otherwise below."
  {"form" "Form type, such as \"10-K\", \"10-Q\" or \"8-K\""
   "start-date" "Only filings from this day on, \"YYYY-MM-DD\""
   "end-date" "Only filings up to this day, \"YYYY-MM-DD\""
   "limit" "The most results to return"
   "include-amends?" "Also amended filings, such as 10-K/A"
   "shape" ":long has one row per value, :wide one row per period"
   "as-of" "Only what had been filed by this day, \"YYYY-MM-DD\""
   "view" ":normalized (default), :as-reported, :standardized or :reclassified"
   "industry" ":standard, :bank, :insurance or :reit; by default from the company's industry code"
   "concepts" "Your own line items, [[label concept ...] ...], in place of the built-in ones"
   "concept" "One XBRL name or several; by default all"
   "remove-tables?" "Leave out the text of tables"
   "exhibit-13?" "Take the MD&A from the annual report in exhibit 13 when the item refers to it"
   "download-all?" "All documents of a filing, not only the main one"
   "skip-existing?" "Skip what is already on disk"})

(def ^:private period-dates
  {"start-date" "Only periods that end on or after this day, \"YYYY-MM-DD\""
   "end-date" "Only periods that end on or before this day, \"YYYY-MM-DD\""})

(def ^:private statement-form
  {"form" "\"10-K\" or \"10-Q\". For foreign companies they also read Forms 20-F and 40-F, and Form 6-K"})

(def groups
  "Id, heading, and for each function its name, what it does and the options
  that need a description of their own."
  [["setup" "Setup and cache"
    [["edgar.api/init!" "Tell the SEC who you are. Call it once, before anything else."]
     ["edgar.api/enable-disk-cache!" "Keep answers on disk between sessions."
      {"dir" "The folder; by default ~/.edgarjure/http-cache"
       "ttl-json-ms" "How long to keep data and indexes, in milliseconds; by default a day"
       "ttl-raw-ms" "How long to keep filings, in milliseconds; by default 30 days"}]
     ["edgar.api/disable-disk-cache!" "Turn the disk cache off. The files stay."]
     ["edgar.api/disk-cache-stats" "Folder, number of entries and bytes; nil when the cache is off."]
     ["edgar.api/clear-disk-cache!" "Delete all entries of the disk cache."
      {"dir" "The folder; by default the one in use"}]
     ["edgar.api/enable-fsds!" "Use the SEC's quarterly Financial Statement Data Sets to improve the income statement of the :reclassified view. Downloads 50 to 130 MB per quarter when first needed."
      {"dir" "The folder; by default ~/.edgarjure/fsds"}]
     ["edgar.api/disable-fsds!" "Stop using these data sets. The files stay."]]]
   ["companies" "Companies"
    [["edgar.api/cik" "The CIK, the SEC's company number, of a ticker."]
     ["edgar.api/ticker" "The ticker of a CIK, or nil."]
     ["edgar.api/company-name" "The name of a company."]
     ["edgar.api/company-metadata" "Industry code, fiscal year end, addresses, exchanges, former names and more."]
     ["edgar.api/company" "Everything the SEC returns about a company, as it is."]
     ["edgar.api/search" "Find companies, funds and people by name."
      {"limit" "The most results to return; the SEC gives at most 10"}]]]
   ["statements" "Statements and ratios"
    [["edgar.api/income" "The income statement." statement-form]
     ["edgar.api/balance" "The balance sheet." statement-form]
     ["edgar.api/cashflow" "The cash flow statement." statement-form]
     ["edgar.api/financials" "All three, as a map with :income, :balance and :cashflow." statement-form]
     ["edgar.api/ratios" "Fifteen financial ratios per fiscal year or quarter."
      {"form" "\"10-K\" for fiscal years, \"10-Q\" for every quarter, over the last twelve months. For foreign companies they also read Forms 20-F and 40-F, and Form 6-K"}]
     ["edgar.api/ratio-definitions" "What each ratio is made of."]
     ["edgar.api/concepts-for" "The XBRL names behind each line item of :income, :balance or :cash-flow."
      {"industry" ":standard, :bank, :insurance or :reit"
       "taxonomy" "\"us-gaap\", or \"ifrs-full\" for the names of companies that report under IFRS"}]
     ["edgar.api/reclass-rules" "The rules of the :reclassified view for :income or :balance."]
     ["edgar.api/unmapped-concepts" "XBRL names met in this session that belong to no line item."
      {"top" "Only this many, the most frequent first"}]
     ["edgar.api/save-unmapped-concepts!" "Write that list to a file."
      {"path" "The file; by default ~/.edgarjure/unmapped-concepts.edn"}]
     ["edgar.api/clear-unmapped-concepts!" "Empty that list."]]]
   ["facts" "Facts, panels and frames"
    [["edgar.api/facts" "All XBRL facts of a company." period-dates]
     ["edgar.api/concepts" "The XBRL names a company has reported, with labels and descriptions."]
     ["edgar.api/panel" "Facts of several companies in one dataset."
      (merge period-dates statement-form)]
     ["edgar.api/pivot" "Facts or a panel with one column per concept."]
     ["edgar.api/frame" "One concept for every company in a period, such as \"CY2023\" or \"CY2023Q4I\"."
      {"taxonomy" "The XBRL taxonomy"
       "unit" "The unit, such as \"USD\" or \"shares\""}]]]
   ["filings" "Find filings"
    [["edgar.api/filings" "The filings of a company, latest first, as maps."]
     ["edgar.api/filings-dataset" "The same as a dataset, with the options of e/filings."]
     ["edgar.api/filing" "The latest filing of a form."
      {"n" "How many filings to go back; 0 is the latest"}]
     ["edgar.api/fund" "A mutual fund or ETF by ticker, series id or class id: its ids and share classes. Nil for the few ETFs that are companies to the SEC, such as SPY; e/filings finds those."]
     ["edgar.api/fund-filings" "The filings of one fund. Its trust, which has the CIK, often files for many."]
     ["edgar.api/latest-effective-filing" "The latest filing of a form, or its amendment if that is newer."]
     ["edgar.api/filing-by-accession" "The filing with an accession number."]
     ["edgar.api/search-filings" "Full-text search in all filings since 2001."
      {"forms" "A vector of form types, such as [\"10-K\" \"10-Q\"]"}]
     ["edgar.api/daily-filings" "Every filing of a day."
      {"filter-fn" "Keep only the filings for which this function returns true"}]
     ["edgar.api/quarterly-index" "Every filing of a quarter, from 1993."]]]
   ["contents" "Read filings"
    [["edgar.api/text" "The main document as plain text."]
     ["edgar.api/html" "The main document as filed."]
     ["edgar.api/item" "One section, such as \"1A\" for Risk Factors."]
     ["edgar.api/items" "All sections, or some of them, in a map by item."
      {"only" "A set of items, such as #{\"7\" \"1A\"}; by default all"}]
     ["edgar.api/tables" "The tables of a filing as datasets."
      {"n" "Only the table at this position, counted from 0"
       "min-rows" "Leave out tables with fewer rows"
       "min-cols" "Leave out tables with fewer columns"}]
     ["edgar.api/filing-facts" "All XBRL facts of one filing, also those broken down along an axis, such as revenue by product or segment, and the tags a company defines for itself."
      {"concept" "Only these XBRL names, one or several; by default all"
       "axis" "Only facts broken down along this axis, or one of several, such as \"ProductOrServiceAxis\""
       "dimensions?" "false for only the values of the whole company, true for only those broken down along an axis; by default both"
       "text-blocks?" "Also whole notes and tables that are tagged as one fact, as text"}]
     ["edgar.api/obj" "Forms 3, 4, 5, 13F, 13D/G, D, NPORT-P (fund portfolios) and DEF 14A (proxy statements) as data."]
     ["edgar.api/exec-comp" "Executive pay: the Summary Compensation Table of a proxy statement, one row per person and year."]
     ["edgar.api/pay-vs-performance" "The pay-versus-performance table of a proxy statement, which they have since 2023: one row per fiscal year with the pay of the chief executive and of the other top executives, the return of the stock and net income."]
     ["edgar.api/exhibits" "The exhibits of a filing."]
     ["edgar.api/exhibit" "The exhibit of a type, such as \"EX-21.1\"."]
     ["edgar.api/filing-index" "All documents of a filing, and who filed it."]
     ["edgar.api/filing-document" "One document of a filing, by file name."]
     ["edgar.api/doc-url" "The address of a document at the SEC."]
     ["edgar.api/xbrl-docs" "The XBRL files of a filing."]]]
   ["downloads" "Save to disk"
    [["edgar.api/save!" "Save the main document of a filing."]
     ["edgar.api/save-all!" "Save all documents of a filing."]
     ["edgar.download/download-filings!" "Save the filings of a company."]
     ["edgar.download/download-batch!" "Save the filings of several companies."
      {"parallelism" "How many companies to work on at the same time"}]
     ["edgar.download/download-index!" "Save the SEC's quarterly indexes for a range of years."
      {"type" "\"company\", \"form\" or \"master\""
       "quarters" "Which quarters"}]
     ["edgar.extract/batch-extract!" "Save sections of many filings as EDN files."
      {"items" "A set of items, such as #{\"7\" \"1A\"}; by default all"}]]]])

(def aliases
  "Second names, which the page only mentions."
  {"edgar.api/income-statement" "edgar.api/income"
   "edgar.api/balance-sheet" "edgar.api/balance"
   "edgar.api/cash-flow" "edgar.api/cashflow"
   "edgar.api/search-companies" "edgar.api/search"})

(defn- short-name [qualified]
  (-> qualified
      (str/replace "edgar.api/" "e/")
      (str/replace "edgar." "")))

(defn- api-url [qualified]
  (let [[namespace-name function] (str/split qualified #"/")]
    (str config/cljdoc-url "/" config/version "/api/" namespace-name "#" function)))

(defn- described-options
  "The options of a function in the library's order, then those that only the
  descriptions know, since the library does not list them."
  [{:keys [options]} own]
  (concat (for [{:keys [name default]} options]
            [name default (own name)])
          (for [[name text] own
                :when (not-any? #(= name (:name %)) options)]
            [name nil text])))

(def functions
  "Every function of the page as a map, in order."
  (for [[group _ entries] groups
        [qualified summary own] entries
        :let [recorded (get-in @snippets/recorded [:api qualified])
              own (or own {})]]
    {:group group
     :qualified qualified
     :name (short-name qualified)
     :id (str "fn-" (second (str/split qualified #"/")))
     :summary summary
     :arguments (:arguments recorded)
     :options (for [[name default text] (described-options recorded own)]
                {:name name :default default :text (or text (options name))})}))

(defn- function-entry [{:keys [id qualified name summary arguments options]}]
  [:div.function {:id id}
   [:h3 [:a {:href (str "#" id)} [:code name]]
    (for [argument arguments]
      (list " " [:code.argument argument]))]
   [:p summary " "
    [:a.small {:href (api-url qualified) :aria-label (str name " in the API docs")} "API docs"]]
   (when (seq options)
     [:dl
      (for [{option :name :keys [default text]} options]
        [:div
         [:dt [:code ":" option]]
         [:dd text
          (when (and default (not (#{"nil" "false"} default)))
            (list ". Default: " [:code default]))]])])])

(def topic
  {:slug "reference"
   :title "Functions and options"
   :description "Every function of edgarjure with its arguments, options and defaults on one page."
   :summary "Every function on one page, with its arguments, options and defaults."
   :lead (list "Every function with its arguments, options and defaults. "
               [:code "e"] " stands for " [:code "edgar.api"] ", " [:code "download"] " for "
               [:code "edgar.download"] " and " [:code "extract"] " for " [:code "edgar.extract"] ".")
   :sections
   (let [by-group (group-by :group functions)]
     (vec
      (for [[id heading] groups]
        [(str "ref-" id) heading
         (list
          (when (= id "setup")
            [:p "Options are keywords after the arguments, as in "
             [:code "(e/income \"AAPL\" :shape :wide)"]
             ". Where a function takes a " [:code "ticker-or-cik"] ", both work. A "
             [:code "filing-map"] " is what the functions under "
             [:a {:href (url "/guide/reference/#ref-filings")} "Find filings"] " return."])
          (map function-entry (by-group id))
          (when (= id "statements")
            [:p "The statements also have long names: " [:code "e/income-statement"] ", "
             [:code "e/balance-sheet"] " and " [:code "e/cash-flow"] "."]))])))})
