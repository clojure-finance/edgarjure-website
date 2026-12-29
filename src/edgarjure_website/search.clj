(ns edgarjure-website.search
  "The index behind the search box: one entry per section of the guide and
  per function. `resources/public/js/site.js` loads and searches it."
  (:require [cheshire.core :as json]
            [clojure.string :as str]
            [edgarjure-website.config :refer [url]]
            [edgarjure-website.guide :as guide]
            [edgarjure-website.guide.reference :as reference]
            [hiccup2.core :as h]))

(defn- text
  "The words of some Hiccup."
  [content]
  (-> (str (h/html content))
      (str/replace #"(?s)<svg.*?</svg>" " ")
      ;; Highlighting splits code into spans, which are no word breaks
      (str/replace #"</?(span|code|a|strong)\b[^>]*>" "")
      (str/replace #"<[^>]*>" " ")
      (str/replace "&lt;" "<")
      (str/replace "&gt;" ">")
      (str/replace "&quot;" "\"")
      (str/replace #"&apos;|&#39;" "'")
      (str/replace "&amp;" "&")
      (str/replace #"\s+" " ")
      str/trim))

(defn entries
  "Maps with `:title`, `:page`, `:url` and `:text`."
  []
  (concat
   (for [{:keys [name id summary options]} reference/functions]
     {:title name
      :page (:title reference/topic)
      :url (str (url (guide/path reference/topic)) "#" id)
      :text (str/join " " (cons summary (mapcat (juxt #(str ":" (:name %)) :text) options)))})
   (for [{:keys [title lead sections] :as topic} guide/pages-in-order
         :when (not= topic reference/topic)
         entry (cons {:title title :page "Guide" :url (url (guide/path topic)) :text (text lead)}
                     (for [[id heading content] sections
                           ;; The list of all topics would match everything
                           :when (not= id "topics")]
                       {:title heading
                        :page title
                        :url (str (url (guide/path topic)) "#" id)
                        :text (text content)}))]
     entry)))

(defn index []
  (json/generate-string (entries)))
