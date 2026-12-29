(ns edgarjure-website.guide
  "The guide: one page per topic, in a shared frame. The namespaces below
  `guide/` hold the content; their order in `topics` is that of the site."
  (:require [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.guide.companies :as companies]
            [edgarjure-website.guide.compustat :as compustat]
            [edgarjure-website.guide.downloads :as downloads]
            [edgarjure-website.guide.filings :as filings]
            [edgarjure-website.guide.ownership :as ownership]
            [edgarjure-website.guide.point-in-time :as point-in-time]
            [edgarjure-website.guide.reference :as reference]
            [edgarjure-website.guide.start :as start]
            [edgarjure-website.guide.statements :as statements]
            [edgarjure-website.guide.study :as study]
            [edgarjure-website.layout :as layout]))

(def topics
  "The topics after \"Get started\". The home page lists them too."
  [statements/topic
   compustat/topic
   point-in-time/topic
   companies/topic
   filings/topic
   ownership/topic
   downloads/topic
   study/topic
   reference/topic])

(defn path
  "The site path of a topic."
  [{:keys [slug]}]
  (if slug (str "/guide/" slug "/") "/guide/"))

(def ^:private topic-list
  "The last section of \"Get started\". The ids are those of the sections
  of the former one-page guide, so that old links still lead somewhere."
  ["topics" "Where to go next"
   [:ul.topics
    (for [{:keys [title summary old-id] :as topic} topics]
      [:li {:id old-id}
       [:h3 [:a {:href (url (path topic))} title]]
       [:p summary]])]])

(def pages-in-order
  "All topics as the sidebar lists them."
  (into [(update start/topic :sections conj topic-list)] topics))

(defn- sidebar
  "The list of topics. On small screens it folds: it is open in the HTML, so
  that it works without the script, which closes it."
  [current]
  [:nav.contents {:aria-label "Guide"}
   [:details {:open true}
    [:summary "All topics"]
    [:ul
     (for [topic pages-in-order
           :let [current? (= (:slug topic) (:slug current))]]
       [:li
        [:a.topic (cond-> {:href (url (path topic))}
                    current? (assoc :aria-current "page"))
         (:title topic)]
        (when current?
          [:ul
           (for [[id heading] (:sections topic)]
             [:li [:a {:href (str "#" id)} heading]])])])]]])

(defn- pager [previous following]
  [:nav.pager {:aria-label "Previous and next topic"}
   (when previous
     [:a {:href (url (path previous)) :rel "prev"}
      [:span "Previous"] (:title previous)])
   (when following
     [:a.next {:href (url (path following)) :rel "next"}
      [:span "Next"] (:title following)])])

(defn- page [previous {:keys [title description lead sections] :as topic} following]
  (layout/page
   {:title (str title " · edgarjure")
    :description description
    :path (path topic)
    :body
    [:div.guide
     (sidebar topic)
     [:div.text
      [:section.intro
       [:h1 title]
       [:p.lead lead]]
      (for [[id heading content] sections]
        [:section {:id id}
         [:h2 [:a {:href (str "#" id)} heading]]
         content])
      (pager previous following)
      [:p.small "More detail is in the "
       [:a {:href (str config/repo-url "#readme")} "README"]
       " and the " [:a {:href config/cljdoc-url} "API docs"]
       ". Something wrong or missing? "
       [:a {:href (str config/repo-url "/issues")} "Open an issue"] "."]]]}))

(defn pages
  "The guide's pages: a map from site path to a function that returns the
  page's HTML."
  []
  (into {}
        (for [[previous topic following]
              (partition 3 1 (concat [nil] pages-in-order [nil]))]
          [(path topic) #(page previous topic following)])))
