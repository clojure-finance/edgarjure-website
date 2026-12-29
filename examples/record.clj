(ns record
  "Runs every snippet against the released edgarjure and the live SEC site,
  and writes the results to `examples/outputs.edn`. Start it with `bb record`."
  (:require [clojure.pprint :as pprint]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [edgar.api :as e]
            [edgar.download]
            [edgar.extract]
            [edgarjure-website.config :as config]
            [edgarjure-website.snippets :as snippets]
            [tech.v3.dataset :as ds]))

(def ^:private identity-for-sec
  "The name and address the SEC asks for; EDGAR_IDENTITY replaces it."
  (or (System/getenv "EDGAR_IDENTITY") "Example Docs docs@example.com"))

(defn- cell [value]
  (cond
    (nil? value) ""
    (integer? value) (if (< (abs value) 10000) (str value) (format "%,d" (biginteger value)))
    (number? value) (let [number (double value)]
                      ;; Cents do not matter in large amounts
                      (if (or (== number (Math/rint number)) (<= 10000 (abs number)))
                        (recur (Math/round number))
                        (format "%.3f" number)))
    (or (string? value) (instance? java.time.temporal.Temporal value)) (str value)
    :else (pr-str value)))

(defn- output
  "A result as data for the site: a table for a dataset, else text. Nil for
  nothing to show."
  [value]
  (cond
    (or (nil? value) (var? value)) nil

    (ds/dataset? value)
    {:columns (vec (for [column (ds/columns value)
                         :let [{column-name :name :keys [datatype]} (meta column)]]
                     {:name (if (string? column-name) column-name (pr-str column-name))
                      :numeric? (boolean (#{:int16 :int32 :int64 :float32 :float64} datatype))}))
     :rows (mapv #(mapv cell %) (ds/rowvecs value))}

    :else
    {:text (binding [pprint/*print-right-margin* 76]
             (str/trim (with-out-str (pprint/pprint value))))}))

(defn- evaluate
  "Evaluates all forms in `code` and returns the last value."
  [code]
  (let [reader (java.io.PushbackReader. (java.io.StringReader. code))]
    (loop [value nil]
      (let [form (read {:eof ::end} reader)]
        (cond
          (= ::end form) value
          ;; The reader's own name and address, not ours
          (and (seq? form) (= 'e/init! (first form))) (recur nil)
          :else (recur (eval form)))))))

(defn- record-topic [topic]
  (let [{:keys [preamble snippets]} (snippets/read-topic topic)]
    (binding [*ns* (the-ns 'user)]
      (evaluate preamble)
      (into (sorted-map)
            (for [{:keys [id flags code]} snippets]
              (try
                (let [value (when-not (:not-run flags) (evaluate code))
                      shown (when-not (:no-output flags) (output value))]
                  [id (cond-> {:code code} shown (assoc :output shown))])
                (catch Throwable t
                  (throw (ex-info (str topic "/" id ": " (ex-message (or (ex-cause t) t)))
                                  {} t)))))))))

(defn- signature
  "The arguments of a function: names, and options with their defaults."
  [v]
  (let [[arguments] (:arglists (meta v))
        [required [_ {:keys [keys or]}]] (split-with #(not= '& %) arguments)]
    {:arguments (mapv str required)
     :options (vec (for [option keys]
                     (cond-> {:name (str option)}
                       (contains? or option) (assoc :default (pr-str (get or option))))))}))

(defn- api
  "The functions that the site's reference describes, by qualified name."
  []
  (into (sorted-map)
        (for [v (concat (vals (ns-publics 'edgar.api))
                        (vals (ns-publics 'edgar.download))
                        [#'edgar.extract/batch-extract!])
              :when (:arglists (meta v))]
          [(str (symbol v)) (signature v)])))

(defn- delete-downloads!
  "Removes what the download snippets wrote last time: they would skip it,
  and record other results."
  []
  (doseq [folder ["data/filings" "data/extracted"]
          file (reverse (file-seq (io/file folder)))]
    (io/delete-file file true)))

(defn -main []
  (delete-downloads!)
  (e/init! identity-for-sec)
  ;; Topics are independent; edgarjure keeps all of them together below the
  ;; SEC's rate limit.
  (let [running (mapv #(vector % (future (record-topic %))) snippets/topics)
        outputs (into (sorted-map) (for [[topic result] running] [topic @result]))]
    (spit snippets/outputs-file
          (str ";; Written by `bb record`. Do not edit.\n"
               (with-out-str
                 (pprint/pprint {:version config/version
                                 :date (str (java.time.LocalDate/now))
                                 :api (api)
                                 :outputs outputs}))))
    (println "Recorded" (count (mapcat val outputs)) "snippets in" snippets/outputs-file))
  (shutdown-agents))
