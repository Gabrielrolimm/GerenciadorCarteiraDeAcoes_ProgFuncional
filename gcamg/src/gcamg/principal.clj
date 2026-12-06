(ns gcamg.principal
  (:require [gcamg.core :refer [app]]
            [gcamg.frontend :as frontend]
            [ring.adapter.jetty :refer [run-jetty]])
  (:gen-class))

;; Ponto de entrada da aplicação completa (back-end + front-end).
;;
;; 1. Sobe o servidor HTTP (Jetty) com a API, em segundo plano
;;    (:join? false), como o livro faz nos testes de aceitação
;;    do capítulo 11.
;; 2. Abre o menu do front-end, que conversa com a API via HTTP.
;; 3. Quando o usuário sai do menu, para o servidor e encerra.

(def porta 3000)

(defn -main [& args]
  (let [servidor (run-jetty app {:port porta :join? false})]
    (println (str "API iniciada em http://localhost:" porta))
    (frontend/menu)
    (.stop servidor)
    (println "Ate logo!")
    (System/exit 0)))