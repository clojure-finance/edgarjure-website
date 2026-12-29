(ns edgarjure-website.og-image
  "The picture that link previews show: `bb og-image` draws it with Chrome
  and writes it to `resources/public/img/preview.png`."
  (:require [babashka.fs :as fs]
            [babashka.process :as process]
            [edgarjure-website.as-of :as as-of]
            [hiccup2.core :as h]))

(def ^:private style "
  * { box-sizing: border-box; margin: 0 }
  body { background: #fff; color: #26302d; display: grid; font: 28px/1.4 system-ui, sans-serif;
         gap: 56px; grid-template-columns: 500px 1fr; height: 630px; padding: 64px; width: 1200px }
  .text { align-self: center }
  .name { color: #17594a; font-size: 32px; font-weight: 700 }
  h1 { color: #0f1a17; font-size: 58px; letter-spacing: -0.02em; line-height: 1.1; margin: 20px 0 24px }
  figure { align-self: center }
  .bars { display: grid; gap: 20px; grid-template-columns: repeat(3, 1fr) }
  .plot { border-bottom: 2px solid #5b6964; height: 330px; position: relative }
  .bar { background: #17594a; border-radius: 6px 6px 0 0; bottom: 0; position: absolute; width: 100% }
  .restated .bar { background: #b4540a }
  .was { border-top: 4px dashed #fff; position: absolute; width: 100% }
  .value { bottom: 100%; color: #0f1a17; font-weight: 700; position: absolute; text-align: center; width: 100% }
  .year { color: #5b6964; text-align: center }
  figcaption { font-size: 24px; margin-top: 16px }")

(defn- picture []
  (str "<!DOCTYPE html>"
       (h/html
        [:meta {:charset "utf-8"}]
        [:style (h/raw style)]
        [:div.text
         [:p.name "edgarjure"]
         [:h1 "SEC filings and financials, as Clojure data"]
         [:p "Statements, filings and XBRL facts, as they were known on any date."]]
        [:figure
         [:div.bars
          (for [[year [[_ first-filed] [_ restated]]] (take 3 as-of/years)
                :let [height #(str (* 32 %) "px")]]
            [:div {:class (when (> (- restated first-filed) 0.1) "restated")}
             [:div.plot
              [:div.bar {:style (str "height:" (height restated))}
               [:div.value (format "%.1f" restated)]]
              (when (> (- restated first-filed) 0.1)
                [:div.was {:style (str "bottom:" (height first-filed))}])]
             [:div.year year]])]
         [:figcaption "Apple's net income in $ billions, restated in January 2010. Dashed: as first filed."]])))

(defn draw! []
  (let [folder (fs/create-temp-dir)
        page (fs/path folder "preview.html")
        target (str (fs/absolutize "resources/public/img/preview.png"))]
    (spit (fs/file page) (picture))
    (process/shell {:out :string :err :string}
                   (or (System/getenv "CHROME") "google-chrome")
                   "--headless=new" "--disable-gpu" "--hide-scrollbars"
                   (str "--user-data-dir=" (fs/path folder "profile"))
                   "--window-size=1200,630" (str "--screenshot=" target)
                   (str "file://" page))
    (fs/delete-tree folder)
    (println "Wrote" target)))
