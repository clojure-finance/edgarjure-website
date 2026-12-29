(ns edgarjure-website.guide.downloads
  (:require [edgarjure-website.layout :refer [example]]))

(def topic
  {:slug "downloads"
   :title "Downloads and caching"
   :description "Download SEC filings in bulk within the rate limit, extract sections to disk, and cache requests."
   :summary "Years of filings for a list of companies, within the SEC's rate limit."
   :lead "Keep filings on disk for work on many of them, and do not fetch anything twice."
   :old-id "download"
   :sections
   [["one-company" "One company"
     (list
      (example "downloads" "one")
      [:p "Each filing gets a result with a " [:code ":status"] " of " [:code ":ok"] ", "
       [:code ":skipped"] " or " [:code ":error"] ", so one failure does not stop the rest."])]
    ["batch" "A list of companies"
     (list
      [:p "A batch returns the results by company. With " [:code ":skip-existing?"]
       " you can stop and start again; here, Apple's filings were already there."]
      (example "downloads" "batch"))]
    ["extract" "Only the sections you need"
     (list
      [:p "For text analysis, save single items of many filings as EDN files."]
      (example "downloads" "extract"))]
    ["index-files" "Index files"
     (list
      [:p "The SEC's quarterly indexes list every filing. This saves those of 2024."]
      (example "downloads" "index"))]
    ["limits" "Rate limit and cache"
     (list
      [:p "The SEC allows 10 requests per second. edgarjure stays below that, and tries again when a "
       "request fails for a passing reason."]
      [:p "Answers are cached in memory for up to an hour. To keep them between sessions, turn on the disk cache."]
      (example "downloads" "cache")
      [:p "Filings stay on disk for 30 days, everything else for one."])]]})
