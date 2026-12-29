(ns edgarjure-website.config
  "Site-wide settings."
  (:require [clojure.edn :as edn]))

(def base-path
  "URL prefix the site is served under: GitHub Pages serves a project site
  at `/<repository>`. Use \"\" for a site at the root of its own domain."
  "/edgarjure-website")

(def origin
  "Where the site is served, for the places that need a full address."
  "https://clojure-finance.github.io")

(def version
  "The edgarjure release the site documents, as set in `deps.edn`."
  (get-in (edn/read-string (slurp "deps.edn"))
          [:deps 'com.github.clojure-finance/edgarjure :mvn/version]))

(def install
  "The deps.edn entry for edgarjure."
  (str "{:deps {com.github.clojure-finance/edgarjure\n        {:mvn/version \""
       version "\"}}}"))

(def repo-url "https://github.com/clojure-finance/edgarjure")

(def cljdoc-url "https://cljdoc.org/d/com.github.clojure-finance/edgarjure")

(def clojars-url "https://clojars.org/com.github.clojure-finance/edgarjure")

(defn url
  "The address of a site path such as \"/guide/\"."
  [path]
  (str base-path path))

(defn full-url
  "The same with the host, as search engines and link previews need it."
  [path]
  (str origin (url path)))
