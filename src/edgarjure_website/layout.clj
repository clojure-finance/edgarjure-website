(ns edgarjure-website.layout
  "The frame every page shares: head, top bar and footer."
  (:require [clojure.string :as str]
            [edgarjure-website.config :as config :refer [url]]
            [hiccup2.core :as h]))

(def ^:private nav
  "The top bar's links: label and address."
  [["Guide" (url "/guide/")]
   ["API docs" config/cljdoc-url]
   ["GitHub" config/repo-url]])

(defn- top-bar [path]
  [:header.topbar
   [:div.inner
    [:a.brand {:href (url "/")} "edgarjure"]
    [:nav {:aria-label "Main"}
     [:ul
      (for [[label href] nav]
        [:li [:a (cond-> {:href href}
                   (str/starts-with? (url path) href) (assoc :aria-current "page"))
              label]])]]]])

(def ^:private footer
  [:footer.footer
   [:div.inner
    [:p "edgarjure is part of "
     [:a {:href "https://github.com/clojure-finance"} "clojure-finance"]
     ", open-source finance tools in Clojure. Apache License 2.0."]
    [:p "Not affiliated with the U.S. Securities and Exchange Commission."]]])

(defn code
  "A code block."
  [text]
  [:pre {:tabindex 0} [:code text]])

(defn page
  "A complete HTML page as a string. `path` is the page's site path, such
  as \"/guide/\"; `body` is Hiccup for the content between top bar and
  footer."
  [{:keys [title description path body]}]
  (str
   (h/html
    {:mode :html}
    (h/raw "<!DOCTYPE html>\n")
    [:html {:lang "en"}
     [:head
      [:meta {:charset "utf-8"}]
      [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
      [:title title]
      (when description [:meta {:name "description" :content description}])
      [:link {:rel "icon" :type "image/svg+xml" :href (url "/img/favicon.svg")}]
      [:link {:rel "stylesheet" :href (url "/css/site.css")}]]
     [:body
      [:a.skip-link {:href "#content"} "Skip to content"]
      (top-bar path)
      [:main#content.inner body]
      footer]])))
