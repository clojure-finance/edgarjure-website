(ns edgarjure-website.guide.study
  "A worked example. The text quotes its results: read it again when
  `bb record` changes them."
  (:require [clojure.string :as str]
            [edgarjure-website.config :refer [url]]
            [edgarjure-website.layout :refer [example]]
            [edgarjure-website.snippets :as snippets]))

(def ^:private points
  "Company and its two margins, for those that have both."
  (for [[company then now] (get-in (snippets/snippet "study" "margins") [:output :rows])
        :when (seq now)]
    [company (parse-double then) (parse-double now)]))

(def ^:private labels
  "The points named in the chart, and the side their label is on."
  {"NVIDIA CORP" ["Nvidia" :right]
   "MICROSOFT CORPORATION" ["Microsoft" :right]
   "GILEAD SCIENCES, INC." ["Gilead" :below]
   "INTEL CORP" ["Intel" :right]
   "VERTEX PHARMACEUTICALS INC / MA" ["Vertex" :right]})

(def ^:private low -0.5)
(def ^:private high 0.7)

(defn- x [margin] (+ 48 (* 416 (/ (- margin low) (- high low)))))
(defn- y [margin] (- 372 (* 356 (/ (- margin low) (- high low)))))
(defn- at [number] (format "%.1f" (double number)))
(defn- percent [margin] (str (Math/round (* 100.0 margin)) "%"))

(def chart
  "Operating margins of 2016 and 2026 as a scatter plot, drawn from the
  recorded output."
  [:figure.chart
   [:figcaption [:strong "Operating margin, ten years apart"]
    " Each dot is a company. Above the dashed line, its margin has grown."]
   [:svg {:viewBox "0 0 480 420" :role "img"
          :aria-label "Scatter plot of operating margins known in June 2016 and June 2026. Most companies lie near or above the line of equal margins."}
    (for [tick [-0.4 -0.2 0.0 0.2 0.4 0.6]]
      (list
       [:line {:class (if (zero? tick) "zero" "grid")
               :x1 48 :x2 464 :y1 (at (y tick)) :y2 (at (y tick))}]
       [:line {:class (if (zero? tick) "zero" "grid")
               :x1 (at (x tick)) :x2 (at (x tick)) :y1 16 :y2 372}]
       [:text {:x 42 :y (at (+ 4 (y tick))) :text-anchor "end"} (percent tick)]
       [:text {:x (at (x tick)) :y 390 :text-anchor "middle"} (percent tick)]))
    [:line.equal {:x1 (x low) :y1 (y low) :x2 (x high) :y2 (y high)}]
    [:text {:x 256 :y 412 :text-anchor "middle"} "Known in June 2016"]
    [:text {:x 52 :y 12} "Known in June 2026"]
    (for [[company then now] points
          :let [[label side] (labels company)
                cx (x then)
                cy (y now)]]
      [:g.point
       [:title (str company ": " (percent then) " in 2016, " (percent now) " in 2026")]
       [:circle.target {:cx (at cx) :cy (at cy) :r 12}]
       [:circle.dot {:cx (at cx) :cy (at cy) :r 5}]
       (when label
         [:text.label (if (= side :below)
                        {:x (at cx) :y (at (+ cy 20)) :text-anchor "middle"}
                        {:x (at (+ cx 9)) :y (at (+ cy 4))})
          label])])]])

(def topic
  {:slug "study"
   :title "A study from start to finish"
   :description "A worked example with edgarjure: do companies with high margins keep them? From the sample to the result, without look-ahead bias."
   :summary "Do companies with high margins keep them? A worked example, from the sample to the result."
   :lead "Do companies with high margins keep them? One question, answered with public filings in about 50 lines."
   :sections
   [["sample" "Choose the sample in the past"
     (list
      [:p "Taking today's largest companies would pick the winners. So start from 2015: the 50 "
       "companies that reported the most research and development. A "
       [:a {:href (url "/guide/companies/#cross-sections")} "frame"] " has every filer, also those "
       "that no longer exist."]
      (example "study" "sample")
      [:p "One caveat: a frame has the latest filed figure for a period, so this list may differ slightly from one made in 2016."])]
    ["margins" "Ask what was known at each date"
     (list
      [:p "The operating margin is one of the " [:a {:href (url "/guide/statements/#ratios")} "ratios"] ". With "
       [:a {:href (url "/guide/point-in-time/")} [:code ":as-of"]] ", it comes only from what had been filed by "
       "that day. A company that stopped filing would still return its last margin, however old, so the "
       "function asks for a recent fiscal year."]
      (example "study" "margin")
      [:p "Then do this for the whole sample, at two dates ten years apart. " [:code "pmap"]
       " works on several companies at once, and edgarjure stays within the SEC's rate limit."]
      (example "study" "margins")
      [:p "Of the 50 companies, 36 have a margin in 2016. Foreign ones such as Alibaba are among them: "
       "their annual reports on Form 20-F are read like a 10-K. For the others there is no recent "
       "operating income: Merck, for one, does not report it as a line of its own."])]
    ["result" "The result"
     (list
      chart
      [:p "Sort the companies that have both margins into three groups by their margin in 2016:"]
      (example "study" "thirds")
      [:p "The order of the groups is the same ten years later. Within them much has moved: "
       "Intel went from 25% to a loss, Nvidia from 15% to 60%. The rank correlation says the same: there is "
       "a link, but a moderate one."]
      (example "study" "correlation"))]
    ["missing" "Look at what is missing"
     (list
      [:p "Ten companies have a margin in 2016 but no recent one in 2026."]
      (example "study" "gone")
      [:p "Some were bought, such as EMC, Shire and Allergan. ABB ended its registration with the SEC "
       "in 2024. Others still file, but without a recent operating income under the usual names, such as "
       "Deere. The result holds only for the 26 that remain, and a serious study would have to treat "
       "these cases differently."]
      [:p "A sample this small shows the method, not a finding about the market. To go further, take more "
       "companies from the frame, or repeat the comparison for every year."])]]})
