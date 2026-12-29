(ns edgarjure-website.site
  "The site as a map of pages, and the build that writes it to files."
  (:require [babashka.fs :as fs]
            [clojure.string :as str]
            [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.guide :as guide]
            [edgarjure-website.home :as home]
            [edgarjure-website.layout :as layout]))

(def assets-dir "resources/public")

(def target-dir
  "Where the build goes. The folder holds the whole site, as the deploy
  workflow uploads it to GitHub Pages."
  (str "public" config/base-path))

(defn- not-found-page []
  (layout/page
   {:title "Page not found · edgarjure"
    :path "/404.html"
    :body [:section.intro
           [:h1 "Page not found"]
           [:p "There is nothing at this address. Try the "
            [:a {:href (url "/")} "home page"] " or the "
            [:a {:href (url "/guide/")} "guide"] "."]]}))

(defn pages
  "Every page of the site: a map from site path to a function that returns
  the page's HTML. Paths leave out the base path. A path that ends in a
  slash becomes an `index.html` in that folder."
  []
  (merge {"/" home/page
          "/404.html" not-found-page}
         (guide/pages)))

(defn page-file
  "The file of a site path, relative to the site's folder:
  \"/guide/\" gives \"guide/index.html\"."
  [path]
  (cond-> (subs path 1)
    (str/ends-with? path "/") (str "index.html")))

(defn build!
  "Writes all pages and the files in `resources/public/` to `target-dir`,
  replacing what was there."
  []
  ;; Render first, so a page that throws leaves the last build in place.
  (let [rendered (into {} (for [[path page] (pages)]
                            [(page-file path) (page)]))]
    (fs/delete-tree target-dir)
    (fs/create-dirs target-dir)
    (fs/copy-tree assets-dir target-dir)
    (doseq [[file html] rendered
            :let [target (fs/path target-dir file)]]
      (fs/create-dirs (fs/parent target))
      (spit (fs/file target) html))
    (println "Built" (count rendered) "pages in" target-dir)))
