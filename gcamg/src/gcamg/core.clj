(ns gcamg.core
  (:require [clojure.tools.cli :refer [parse-opts]])
  (:gen-class))

;; (defn- valores-em [arg]
;;   (cond
;;     (.startsWith arg "--de=")
;;       {:de (subs arg 5)}
;;     (.startsWith arg "--para=")
;;       {:para (subs arg 7)}
;;     :else {}
;;   )
;; )

(def opcoes-do-programa
  [["-d" "--de moeda base" "moeda base para converter" :default "eur"]
  ["-p" "--para moeda de destino" "moeda qual quero saber o valor"]]
)

(defn -main
  "Autoria Yasmin Melo e Gabriel Rolim. Plágio é crime."
  [& args]
  (println "Aplicação rodando...")
  (prn "os argumentos são:" (:options (parse-opts args opcoes-do-programa)))
)
