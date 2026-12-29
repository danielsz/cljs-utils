(ns cljs-utils.react.hooks
  (:require ["react" :as react]))

(defn useLens
  [a f]
  (let [[value updateValue] (react/useState (f @a))]
    (react/useEffect
     (fn []
       (let [k (gensym "useLens")]
         (add-watch a k
                    (fn [_ _ _ new-state]
                      (updateValue (f new-state))))
         (fn []
           (remove-watch a k)))))
    value))

(defn useWindowSize []
  ;; Initialize state with undefined width/height so server and client renders match
  ;; Learn more here: https://joshwcomeau.com/react/the-perils-of-rehydration/
  (let [[windowSize setWindowSize] (react/useState {:width nil :height nil})
        handle-resize #(setWindowSize {:width (.-innerWidth js/window) :height (.-innerHeight js/window)})]
    (react/useEffect (fn []
                          (.addEventListener js/window "resize" handle-resize) ;; add event listener
                          (handle-resize);;  Call handler right away so state gets updated with initial window size
                          #(.removeEventListener js/window "resize" handle-resize))
                        #js [])
    windowSize))
