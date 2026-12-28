(ns edgarjure-website.config
  "Site-wide settings.")

(def base-path
  "URL prefix the site is served under: GitHub Pages serves a project site
  at `/<repository>`. Use \"\" for a site at the root of its own domain."
  "/edgarjure-website")

(def version
  "The edgarjure release the site documents."
  "0.5.14")

(def install
  "The deps.edn entry for edgarjure."
  (str "{:deps {com.github.clojure-finance/edgarjure {:mvn/version \""
       version "\"}}}"))

(def repo-url "https://github.com/clojure-finance/edgarjure")

(def cljdoc-url "https://cljdoc.org/d/com.github.clojure-finance/edgarjure")

(def clojars-url "https://clojars.org/com.github.clojure-finance/edgarjure")

(defn url
  "The address of a site path such as \"/guide/\"."
  [path]
  (str base-path path))
