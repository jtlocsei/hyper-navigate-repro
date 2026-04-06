(ns hyper-navigate-repro.app
  (:require [clojure.string :as str]
            [hyper.core :as h]))

(def ^:private port 4000)
(defonce ^:private server* (atom nil))

(def ^:private lorem-sentences
  ["Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua."
   "Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat."
   "Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur."
   "Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum."
   "Integer feugiat scelerisque varius morbi enim nunc faucibus a pellentesque sit amet porttitor eget dolor morbi non."
   "Velit aliquet sagittis id consectetur purus ut faucibus pulvinar elementum integer enim neque volutpat ac tincidunt vitae."
   "Turpis massa tincidunt dui ut ornare lectus sit amet est placerat in egestas erat imperdiet sed euismod nisi porta."
   "Odio pellentesque diam volutpat commodo sed egestas egestas fringilla phasellus faucibus scelerisque eleifend donec pretium."
   "Bibendum est ultricies integer quis auctor elit sed vulputate mi sit amet mauris commodo quis imperdiet massa tincidunt."
   "Egestas purus viverra accumsan in nisl nisi scelerisque eu ultrices vitae auctor eu augue ut lectus arcu bibendum."
   "Neque volutpat ac tincidunt vitae semper quis lectus nulla at volutpat diam ut venenatis tellus in metus vulputate."
   "Aliquam faucibus purus in massa tempor nec feugiat nisl pretium fusce id velit ut tortor pretium viverra suspendisse."])

(defn- long-copy
  [label]
  (for [idx (range 1 37)]
    [:p
     (str label " paragraph " idx ". "
          (str/join " " lorem-sentences))]))

(defn- page-shell
  [page-name target-route target-label]
  [:main
   [:h1 page-name]
   [:p "This page exists to reproduce current Hyper navigation behavior with a minimal setup."]
   [:p "Try scrolling close to the bottom, then use the bottom link to switch pages."]
   [:p "Also try Cmd+Click on macOS or Ctrl+Click on Windows/Linux on either navigation link."]
   [:p [:a (h/navigate target-route) target-label]]
   (long-copy page-name)
   [:p [:a (h/navigate target-route) target-label]]])

(defn page-a
  [_req]
  (page-shell "Page A" :page-b "Go to page B"))

(defn page-b
  [_req]
  (page-shell "Page B" :page-a "Go to page A"))

(def routes
  [["/a" {:name  :page-a
          :title "Page A"
          :get   #'page-a}]
   ["/b" {:name  :page-b
          :title "Page B"
          :get   #'page-b}]])

(defn start!
  []
  (or @server*
      (let [handler (h/create-handler #'routes)
            stop-fn (h/start! handler {:port port})]
        (reset! server* stop-fn)
        stop-fn)))

(defn stop!
  []
  (when-let [stop-fn @server*]
    (h/stop! stop-fn)
    (reset! server* nil))
  nil)

(defn restart!
  []
  (stop!)
  (start!))

(defn -main
  [& _args]
  (start!)
  (println (str "Hyper navigate repro running at http://localhost:" port "/a"))
  @(promise))

(comment
  (restart!)
  :_)
  ;; REPL workflow
  ;;
  ;; 1. Load or reload the namespace.
  ;;    (require '[hyper-navigate-repro.app :as app] :reload)
  ;;
  ;; 2. Start the server.
  ;;    (app/start!)
  ;;
  ;; 3. Open the repro app in your browser.
  ;;    http://localhost:4000/a
  ;;
  ;; 4. Reproduce the current behavior.
  ;;    - Scroll near the bottom of page A.
  ;;    - Click the bottom "Go to page B" link.
  ;;    - Observe that page B keeps the old scroll position.
  ;;    - Try Cmd+Click or Ctrl+Click on either navigate link.
  ;;    - Observe that it does not open in a new tab as expected.
  ;;
  ;; 5. Restart after code changes.
  ;;    (app/restart!)
  ;;
  ;; 6. Stop the server when you're done.
  ;;    (app/stop!)

