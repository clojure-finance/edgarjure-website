(ns edgarjure-website.serve
  "A local preview: the built files, rebuilt when a source file changed."
  (:require [babashka.fs :as fs]
            [babashka.process :as process]
            [clojure.string :as str]
            [edgarjure-website.config :as config :refer [url]]
            [edgarjure-website.site :as site]
            [org.httpkit.server :as http]))

(def ^:private content-types
  {"html" "text/html; charset=utf-8"
   "css" "text/css; charset=utf-8"
   "js" "text/javascript; charset=utf-8"
   "json" "application/json"
   "xml" "application/xml"
   "svg" "image/svg+xml"
   "png" "image/png"
   "jpg" "image/jpeg"
   "webp" "image/webp"
   "ico" "image/x-icon"
   "woff2" "font/woff2"})

(defn- sources
  "Modification times by path. Any edit, new file or deletion changes it."
  []
  (into {}
        (for [root ["bb.edn" "deps.edn" "examples" "src" "resources"]
              file (if (fs/directory? root) (fs/glob root "**") [root])]
          [(str file) (fs/file-time->millis (fs/last-modified-time file))])))

(defn- rebuild
  "Runs `bb build` in a new process, so changed code is loaded afresh.
  Returns nil, or the error output if the build failed."
  []
  (let [{:keys [exit out err]} @(process/process ["bb" "build"]
                                                 {:out :string :err :string})]
    (when-not (zero? exit)
      (str "The build failed.\n\n" err out))))

(defn- refresh!
  "Rebuilds if the sources differ from those of the last build in `state`.
  Returns the error of the last build, or nil."
  [state]
  (locking state
    (let [now (sources)]
      (when (not= now (:sources @state))
        (reset! state {:sources now :error (rebuild)}))
      (:error @state))))

(defn- file-response [status file]
  {:status status
   :headers {"Content-Type" (get content-types (fs/extension file)
                                 "application/octet-stream")
             "Cache-Control" "no-store"}
   :body (fs/file file)})

(defn- find-file
  "The built file for a site path, or nil. Never one outside the site."
  [path]
  (let [root (fs/absolutize site/target-dir)
        file (fs/normalize (fs/path root (site/page-file path)))]
    (when (and (fs/starts-with? file root) (fs/regular-file? file))
      file)))

(defn- handler [state]
  (fn [{:keys [uri]}]
    (let [base (str config/base-path "/")]
      (if-not (str/starts-with? uri base)
        {:status 302 :headers {"Location" base}}
        (if-let [error (refresh! state)]
          {:status 500
           :headers {"Content-Type" "text/plain; charset=utf-8"}
           :body error}
          (let [path (java.net.URLDecoder/decode
                      (subs uri (count config/base-path)) "UTF-8")]
            (cond
              (find-file path)
              (file-response 200 (find-file path))

              ;; As GitHub Pages does: /guide goes to /guide/
              (find-file (str path "/"))
              {:status 302 :headers {"Location" (str uri "/")}}

              :else
              (file-response 404 (find-file "/404.html")))))))))

(defn serve!
  "Serves the site on this machine only, until interrupted."
  [port]
  (http/run-server (handler (atom nil)) {:ip "127.0.0.1" :port port})
  (println (str "Serving http://localhost:" port (url "/")))
  @(promise))
