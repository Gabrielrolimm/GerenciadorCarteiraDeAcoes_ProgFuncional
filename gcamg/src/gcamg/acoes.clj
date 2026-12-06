(ns gcamg.acoes
  (:require [clj-http.client :as http])
  (:gen-class))

(defn cabecalhos []
  (if-let [chave (System/getenv "BRAPI_API_KEY")]
    {"Authorization" (str "Bearer " chave)}
    {}))

(defn buscar-acao [ticker]
  (let [resposta
        (http/get
         (str "https://brapi.dev/api/quote/" ticker)
         {:headers (cabecalhos)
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

(defn buscar-preco-atual [ticker]
  (:ultimo-preco
   (organizar-dados (buscar-acao ticker))))

(defn buscar-precos-carteira [tickers]
  (into {}
        (map (fn [ticker]
               [ticker (buscar-preco-atual ticker)])
             tickers)))