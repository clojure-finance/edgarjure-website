(ns edgarjure-website.site-test
  (:require [babashka.fs :as fs]
            [clojure.string :as str]
            [clojure.test :refer [deftest is]]
            [edgarjure-website.config :as config]
            [edgarjure-website.site :as site]))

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
