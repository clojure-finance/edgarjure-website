(ns edgarjure-website.layout
  "The frame every page shares: head, top bar and footer."
  (:require [clojure.string :as str]
            [edgarjure-website.config :as config :refer [url]]
            [hiccup2.core :as h]))

(def ^:private nav
  "The top bar's links: label and address. Those to other sites get an arrow."
  [["Guide" (url "/guide/")]
   ["API docs" config/cljdoc-url]
   ["GitHub" config/repo-url]])

(defn- top-bar [path]
  [:header.topbar
   [:div.inner
    [:a.brand {:href (url "/")}
     [:img {:src (url "/img/favicon.svg") :alt "" :width 24 :height 24}]
     "edgarjure"]
    [:a.version {:href config/clojars-url :title "Latest release, on Clojars"}
     config/version]
    [:nav {:aria-label "Main"}
     [:ul
      (for [[label href] nav]
        [:li [:a (cond-> {:href href}
                   (str/starts-with? (url path) href) (assoc :aria-current "page"))
              label
              (when-not (str/starts-with? href "/")
                [:span.arrow {:aria-hidden "true"} "↗"])]])]]]])

(def ^:private footer
  [:footer.footer
   [:div.inner
    [:p "edgarjure is part of "
     [:a {:href "https://github.com/clojure-finance"} "clojure-finance"]
     ", open-source finance tools in Clojure. Apache License 2.0."]
    [:p "Not affiliated with the U.S. Securities and Exchange Commission."]]])

(def ^:private token
  "Comment, string, keyword, or the name behind an opening parenthesis."
  #"(;[^\n]*)|(\"(?:\\.|[^\"\\])*\")|(:[\w./?!-]+)|(?<=\()([^\s()\[\]{}\"]+)")

(defn- highlight
  "Clojure code as Hiccup, with a span around each token."
  [text]
  (let [matcher (re-matcher token text)]
    (loop [from 0, out []]
      (if (.find matcher)
        (let [group (first (filter #(.group matcher (int %)) [1 2 3 4]))]
          (recur (.end matcher)
                 (conj out
                       (subs text from (.start matcher))
                       [:span {:class (["comment" "string" "keyword" "call"] (dec group))}
                        (.group matcher)])))
        (seq (conj out (subs text from)))))))

(defn code
  "A block of Clojure code. The script adds a copy button."
  [text]
  [:div.code [:pre {:tabindex 0} [:code (highlight text)]]])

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
      (when description
        (list [:meta {:name "description" :content description}]
              ;; For link previews
              [:meta {:property "og:title" :content title}]
              [:meta {:property "og:description" :content description}]
              [:meta {:property "og:type" :content "website"}]))
      [:link {:rel "icon" :type "image/svg+xml" :href (url "/img/favicon.svg")}]
      [:link {:rel "stylesheet" :href (url "/css/site.css")}]
      [:script {:src (url "/js/site.js") :defer true}]]
     [:body
      [:a.skip-link {:href "#content"} "Skip to content"]
      (top-bar path)
      [:main#content.inner body]
      footer]])))
