(ns downloads
  (:require [edgar.api :as e]))

;;; one
(require '[edgar.download :as download])

(download/download-filings! "AAPL" "data/filings" :form "10-K" :limit 2)

;;; batch
(-> (download/download-batch! ["AAPL" "MSFT"] "data/filings"
                              :form "10-K" :limit 2 :skip-existing? true)
    (update-vals #(frequencies (map :status %))))

;;; extract
(require '[edgar.extract :as extract])

(extract/batch-extract! (e/filings "AAPL" :form "10-K" :limit 2)
                        "data/extracted"
                        :items #{"7" "1A"}
                        :skip-existing? true)

;;; index :not-run
(download/download-index! 2024 2024 "data/index" :type "master")

;;; cache :not-run
(e/enable-disk-cache!)   ; in ~/.edgarjure/http-cache
(e/disk-cache-stats)     ; number of entries and bytes
(e/clear-disk-cache!)    ; delete them
(e/disable-disk-cache!)  ; back to memory only
