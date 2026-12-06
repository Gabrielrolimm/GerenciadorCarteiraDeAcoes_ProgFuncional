(ns gcamg.core
  (:require [gcamg.transacoes :as transacoes]
            [gcamg.acoes :as acoes]
            [compojure.core :refer :all]
            [compojure.route :as route]
            [cheshire.core :as json]
            [ring.middleware.defaults :refer [wrap-defaults
                                              site-defaults]])
  (:gen-class))


(defn exibir-carteira [posicoes valor-total]
  (println "\n========== MINHA CARTEIRA ==========\n")

  (run!
   println
   (map (fn [[ticker dados]]
          (str "Acao: " ticker
               "\nQuantidade: " (:quantidade dados)
               "\nCotacao atual: R$ " (:preco-atual dados)
               "\nValor da posicao: R$ " (:valor-total dados)
               "\n"))
        posicoes))

  (println "====================================")
  (println "PATRIMoNIO TOTAL: R$" valor-total)
  (println "===================================="))

(defn acao-como-json [ticker]
  (let [acao (acoes/buscar-acao ticker)
        dados (acoes/organizar-dados acao)]
    {:headers {"Content-Type" "application/json; charset=utf-8"}
     :body (json/generate-string dados)}))

(defroutes app-routes
  (GET "/" []
    "Gerenciador de Carteira de Ações funcionando!")
  
  (GET "/acoes/:ticker" [ticker]
    (acao-como-json ticker)) 
  
  (POST "/compras" requisicao
    (let [dados (json/parse-string
                 (slurp (:body requisicao))
                 true)
          resultado (transacoes/registrar-transacao
                     {:tipo :compra
                      :ticker (:ticker dados)
                      :quantidade (:quantidade dados)})]
      {:status (if (:sucesso resultado) 201 400)
       :headers {"Content-Type" "application/json; charset=utf-8"}
       :body (json/generate-string resultado)}))
  
  (POST "/vendas" requisicao
    (let [dados (json/parse-string
                 (slurp (:body requisicao))
                 true)
          resultado (transacoes/registrar-transacao
                     {:tipo :venda
                      :ticker (:ticker dados)
                      :quantidade (:quantidade dados)})]
      {:status (if (:sucesso resultado) 201 400)
       :headers {"Content-Type" "application/json; charset=utf-8"}
       :body (json/generate-string resultado)}))

  (route/not-found "Recurso não encontrado"))

(def app
  (wrap-defaults app-routes
                 (assoc site-defaults :security false)))

  (defn -main [& args]
  
    (transacoes/registrar-transacao
     {:tipo :compra
      :ticker "PETR4"
      :quantidade 10})
  
    (transacoes/registrar-transacao
     {:tipo :venda
      :ticker "PETR4"
      :quantidade 5})
  
    (transacoes/registrar-transacao
     {:tipo :venda
      :ticker "PETR4"
      :quantidade 10})
    
    (transacoes/registrar-transacao
     {:tipo :transferencia
      :ticker "PETR4"
      :quantidade 2})
    
    (println "Extrato:")
    (println
     (transacoes/listar-transacoes-periodo
      (java.util.Date. 126 11 1)
      (java.util.Date. 126 11 31)))
  
    (let [saldo (transacoes/calcular-saldo-carteira)
          tickers (keys saldo)
          precos (acoes/buscar-precos-carteira tickers)
          posicoes (transacoes/calcular-valor-por-acao precos)
          valor-total (transacoes/calcular-valor-total-carteira precos)]
      
      (transacoes/calcular-valor-por-acao precos)
      (exibir-carteira posicoes valor-total)
    
      ))
