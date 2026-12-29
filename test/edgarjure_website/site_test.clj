(ns edgarjure-website.site-test
  (:require [babashka.fs :as fs]
            [clojure.string :as str]
            [clojure.test :refer [deftest is]]
            [edgarjure-website.config :as config]
            [edgarjure-website.guide.reference :as reference]
            [edgarjure-website.search :as search]
            [edgarjure-website.site :as site]
            [edgarjure-website.snippets :as snippets]))

(def ^:private rendered
  "Every page as HTML, by the path of its file."
  (delay
    (into {}
          (for [[path page] (site/pages)]
            [(site/page-file path) (page)]))))

(defn- ids [html]
  (set (map second (re-seq #"\sid=\"([^\"]*)\"" html))))

(defn- links [html]
  (->> (re-seq #"\s(?:href|src)=\"([^\"]*)\"" html)
       (map #(str/replace (second %) "&amp;" "&"))))

(defn- broken
  "Why `link` on the page in `page-file` leads nowhere, or nil if it is
  fine. Links to other sites are not checked."
  [page-file link]
  (let [[target fragment] (str/split link #"#" 2)]
    (cond
      (re-find #"^(https?:|mailto:)" link) nil

      (and (seq target)
           (not (str/starts-with? target (str config/base-path "/"))))
      "outside the base path"

      :else
      (let [file (if (seq target)
                   (site/page-file (subs target (count config/base-path)))
                   page-file)
            html (@rendered file)]
        (cond
          (not (or html (fs/regular-file? (fs/path site/assets-dir file))))
          "no such page or file"

          (and (seq fragment) html (not ((ids html) fragment)))
          "no such anchor")))))

(deftest every-page-renders
  (is (contains? @rendered "index.html"))
  (is (contains? @rendered "404.html"))
  (doseq [[file html] @rendered]
    (is (str/starts-with? html "<!DOCTYPE html>") file)
    (is (re-find #"<title>[^<]+</title>" html) file)
    (is (= 1 (count (re-seq #"<h1[ >]" html))) file)))

(deftest internal-links-resolve
  (doseq [[file html] @rendered
          link (links html)]
    (is (nil? (broken file link)) (str link " in " file))))

(deftest broken-links-are-found
  (is (nil? (broken "index.html" "#content")))
  (is (= "no such anchor" (broken "index.html" "#nowhere")))
  (is (= "no such page or file"
         (broken "index.html" (config/url "/nowhere/"))))
  (is (= "outside the base path" (broken "index.html" "/css/site.css"))))

(deftest former-guide-links-resolve
  (doseq [id ["setup" "companies" "statements" "as-of" "many-companies"
              "filings" "ownership" "download"]]
    (is (nil? (broken "index.html" (config/url (str "/guide/#" id)))) id)))

(deftest outputs-are-up-to-date
  (let [{:keys [version outputs]} @snippets/recorded]
    (is (= config/version version) "run `bb record` for the new version")
    (doseq [topic snippets/topics]
      (is (= (into {} (map (juxt :id :code)) (:snippets (snippets/read-topic topic)))
             (update-vals (outputs topic) :code))
          (str "examples/" topic ".clj changed: run `bb record`")))))

(deftest every-snippet-is-shown
  (let [sources (str/join (map slurp (map str (fs/glob "src" "**.clj"))))]
    (doseq [topic snippets/topics
            {:keys [id]} (:snippets (snippets/read-topic topic))]
      ;; A plain boolean, or a failure prints all sources
      (is (true? (boolean (some #(str/includes? sources (str % " \"" topic "\" \"" id "\""))
                                ["example" "snippet"])))
          (str topic "/" id " is on no page")))))

(deftest reference-is-complete
  (let [api (:api @snippets/recorded)
        shown (map :qualified reference/functions)]
    (is (= (set (keys api)) (into (set shown) (keys reference/aliases)))
        "functions of the library and of the reference page")
    (is (apply distinct? (map :id reference/functions)))
    (doseq [{:keys [qualified options]} reference/functions
            {:keys [name text]} options]
      (is (seq text) (str qualified " :" name " has no description")))))

(deftest search-leads-somewhere
  (doseq [{:keys [title url text]} (search/entries)]
    (is (seq text) title)
    (is (nil? (broken "index.html" url)) url)))

(deftest pages-have-full-addresses
  (doseq [[path _] (dissoc (site/pages) "/404.html")
          :let [html (@rendered (site/page-file path))]]
    (is (str/includes? html (str "href=\"" (config/full-url path) "\" rel=\"canonical\"")) path)
    (is (str/includes? (site/sitemap) (str "<loc>" (config/full-url path) "</loc>")) path))
  (is (fs/regular-file? (fs/path site/assets-dir "img/preview.png"))))

(deftest compustat-is-named-only-where-needed
  ;; The name of an option of the library; besides that, the footer's notice.
  (doseq [[file html] @rendered
          :let [[head body] (str/split html #"</head>" 2)
                [content footer] (str/split body #"<footer" 2)]]
    (is (not (re-find #"(?i)compustat|S&amp;P" head)) (str "in the head of " file))
    (is (or (#{"guide/statements/index.html" "guide/reference/index.html"} file)
            (not (re-find #"(?i)compustat" content)))
        (str "on " file))
    (is (str/includes? footer "is a registered trademark of S&amp;P Global") file)))
