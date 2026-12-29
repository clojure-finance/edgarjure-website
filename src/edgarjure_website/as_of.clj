(ns edgarjure-website.as-of
  "The demo of `:as-of` on the home page and in the guide: Apple's net income as it was known on
  a date the reader picks. Without JavaScript it shows the first date.
  `resources/public/js/site.js` moves it; all data and text are here.")

(def ^:private first-day "2009-10-27")
(def ^:private last-day "2010-12-31")

(def ^:private filings
  "Apple's annual reports in the demo's range: filing date, label, form, and
  what the reader sees from that day on."
  [["2009-10-27" "27 Oct 2009" "10-K"
    "The 2009 annual report says Apple earned $5.7 billion."]
   ["2010-01-25" "25 Jan 2010" "10-K/A"
    "Apple restates under new accounting rules: 2009 is now $8.2 billion, 44% more than first filed (dashed line)."]
   ["2010-10-27" "27 Oct 2010" "10-K"
    "The 2010 annual report adds a new year."]])

(def ^:private years
  "Net income in billions of dollars by fiscal year, with the filing date
  each value is known from. From `(e/income \"AAPL\" :as-of …)`."
  [["2007" [["2009-10-27" 3.496] ["2010-01-25" 3.495]]]
   ["2008" [["2009-10-27" 4.834] ["2010-01-25" 6.119]]]
   ["2009" [["2009-10-27" 5.704] ["2010-01-25" 8.235]]]
   ["2010" [["2010-10-27" 14.013]]]])

(def ^:private scale-max 14.013)

(defn- percent [value]
  (format "%.1f%%" (* 100 (/ value scale-max))))

(defn- day [date]
  (.toEpochDay (java.time.LocalDate/parse date)))

(defn- versions
  "Values as the script reads them: \"date value height;…\"."
  [known]
  (apply str (interpose ";" (for [[date value] known]
                              (str date " " (format "%.1f" value) " " (percent value))))))

(defn- bar [[year known]]
  (let [[date value] (first known)
        shown? (= date first-day)]
    [:li {:data-versions (versions known) :class (when-not shown? "unknown")}
     [:span.plot
      [:span.was {:style (str "height:" (percent value))}]
      [:span.bar {:style (str "height:" (if shown? (percent value) "0%"))}
       [:span.value (if shown? (format "%.1f" value) "not filed")]]]
     [:span.year year]]))

(defn demo []
  [:figure.asof {:data-asof true}
   [:figcaption
    [:strong "What did investors know, and when?"]
    " Apple's net income by fiscal year, in billions of dollars."]
   [:ol.bars (map bar years)]
   [:p.note {:aria-live "polite"} (get-in filings [0 3])]
   [:div.controls {:hidden true}
    [:label {:for "asof-date"} "Drag the date"]
    [:input#asof-date {:type "range" :min (day first-day) :max (day last-day)
                       :value (day first-day)}]
    [:div.filings {:role "group" :aria-label "Jump to a filing"}
     (for [[date label form note] filings]
       [:button {:type "button" :data-date date :data-note note}
        [:span form] " " label])]]
   [:pre [:code "(e/income \"AAPL\" :as-of \"" [:span.date first-day] "\")"]]])
