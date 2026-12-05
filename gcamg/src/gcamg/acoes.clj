(ns gcamg.acoes
  (:require [clj-http.client :as http]))

(defn buscar-acao [ticker]
  (let [resposta
        (http/get
         (str "https://brapi.dev/api/quote/" ticker)
         {:headers {"Authorization"
                    (str "Bearer " (System/getenv "BRAPI_API_KEY"))}
          :as :json
          :accept :json
          :throw-exceptions false})]
    (get-in resposta [:body :results 0])))

(defn organizar-dados [acao]
  {:codigo (:symbol acao)
   :nome (:longName acao)
   :ultimo-preco (:regularMarketPrice acao)
   :preco-maximo (:regularMarketDayHigh acao)
   :preco-minimo (:regularMarketDayLow acao)
   :preco-abertura (:regularMarketOpen acao)
   :preco-fechamento (:regularMarketPreviousClose acao)
   :horario (:regularMarketTime acao)})
