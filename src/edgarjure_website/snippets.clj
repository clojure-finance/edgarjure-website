(ns edgarjure-website.snippets
  "The code examples in `examples/` and their recorded outputs. Used by the
  site (Babashka) and by `examples/record.clj` (JVM).

  A file holds the snippets of one topic. A line `;;; id` begins a snippet;
  what stands before the first one is run but not shown. After the id:
  `:no-output` runs a snippet without showing its result, `:not-run` only
  shows it."
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.string :as str]))

(def outputs-file "examples/outputs.edn")

(def topics
  "The files in `examples/`, without `.clj`."
  ["start" "statements" "compustat" "point_in_time" "companies" "filings"
   "ownership" "downloads" "study"])

(defn parse
  "The snippets in `text`: `:preamble` and `:snippets`, a vector of maps
  with `:id`, `:flags` and `:code`."
  [text]
  (let [[preamble & parts] (str/split text #"(?m)^;;; ")]
    {:preamble preamble
     :snippets (vec (for [part parts
                          :let [[line code] (str/split part #"\n" 2)
                                [id & flags] (str/split (str/trim line) #"\s+")]]
                      {:id id
                       :flags (set (map edn/read-string flags))
                       :code (str/trim code)}))}))

(defn read-topic [topic]
  (parse (slurp (io/file "examples" (str topic ".clj")))))

(def ^:private by-id
  (delay (into {} (for [topic topics
                        snippet (:snippets (read-topic topic))]
                    [[topic (:id snippet)] snippet]))))

(def recorded
  "What `bb record` wrote: `:version`, `:date`, `:outputs` by topic and id,
  and `:api`, the library's functions with their arguments."
  (delay (edn/read-string (slurp outputs-file))))

(defn snippet
  "The snippet `id` of `topic` with its recorded `:output`, if it has one."
  [topic id]
  (let [found (or (@by-id [topic id])
                  (throw (ex-info (str "No snippet " id " in " topic) {})))]
    (assoc found :output (get-in @recorded [:outputs topic id :output]))))
