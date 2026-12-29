(ns study
  (:require [edgar.api :as e]
            [tech.v3.dataset :as ds]))

;;; sample
(def sample
  (-> (e/frame "ResearchAndDevelopmentExpense" "CY2015")
      (ds/head 50)))

(-> sample
    (ds/select-columns [:entityName :val])
    (ds/head 5))

;;; margin :no-output
(defn margin-on
  "The latest operating margin known on a date, or nil if there is
  none for a fiscal year that ended after `oldest`."
  [cik date oldest]
  (->> (ds/rows (e/ratios cik :as-of date))
       (filter #(and (= "Operating Margin" (:ratio %))
                     (pos? (compare (str (:end %)) oldest))))
       first
       :val))

;;; margins
(def margins
  (-> (pmap (fn [{:keys [cik entityName]}]
              {:company entityName
               :then (margin-on cik "2016-06-30" "2014-12-31")
               :now (margin-on cik "2026-06-30" "2024-12-31")})
            (ds/rows sample))
      (ds/->dataset)
      (ds/drop-missing :then)
      (ds/sort-by-column :then >)))

margins

;;; thirds
(require '[tech.v3.datatype.functional :as dfn])

(def both (ds/drop-missing margins :now))

(ds/->dataset
 (for [[group rows] (map vector ["highest" "middle" "lowest"]
                         (partition-all (Math/ceilDiv (ds/row-count both) 3)
                                        (ds/rows both)))]
   {:margin-in-2016 group
    :companies (count rows)
    :median-then (dfn/median (map :then rows))
    :median-now (dfn/median (map :now rows))}))

;;; correlation
(dfn/spearmans-correlation (both :then) (both :now))

;;; gone
(->> (ds/rows margins)
     (remove :now)
     (mapv :company))
