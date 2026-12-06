(ns gcamg.core
  (:require [gcamg.transacoes :as transacoes]
            [gcamg.acoes :as acoes]
            [gcamg.db :as db]
            [compojure.core :refer :all]
            [compojure.route :as route]
            [cheshire.core :as json]
            [ring.middleware.defaults :refer [wrap-defaults
                                              api-defaults]]
            [ring.middleware.json :refer [wrap-json-body]])
  (:gen-class))

(defn como-json [conteudo & [status]]
  {:status (or status 200)
   :headers {"Content-Type" "application/json; charset=utf-8"}
   :body (json/generate-string conteudo)})

(defn acao-como-json [ticker]
  (let [acao (acoes/buscar-acao ticker)]
    (if (nil? acao)
      (como-json {:mensagem "Acao nao encontrada."} 404)
      (como-json (acoes/organizar-dados acao)))))

(defn saldo-como-json []
  (let [saldo  (transacoes/calcular-saldo-carteira (db/transacoes))
        precos (acoes/buscar-precos-carteira (keys saldo))]
    (como-json {:posicoes    (transacoes/calcular-valor-por-acao saldo precos)
                :valor-total (transacoes/calcular-valor-total-carteira saldo precos)})))

(defn extrato-como-json [filtros]
  (let [inicio (:inicio filtros)
        fim    (:fim filtros)]
    (if (and (transacoes/data-valida? inicio)
             (transacoes/data-valida? fim))
      (como-json {:transacoes (transacoes/transacoes-no-periodo
                               (db/transacoes) inicio fim)})
;; a essa altura a vontade era que a mensagem de erro fosse: ANIMAL AINDA NAO ENTENDEU QUE TEM QUE SER AAAA-MM-DD???
      (como-json {:mensagem "Informe uma data válida para inicio e fim, no formato AAAA-MM-DD."} 422))))

(defn registrar-como-json [tipo dados]
  (let [transacao {:tipo tipo
                   :ticker (:ticker dados)
                   :quantidade (:quantidade dados)
                   :data (:data dados)}
        erro (transacoes/validar transacao (db/transacoes))]
    (if erro
      (como-json {:sucesso false :mensagem erro} 422)
      (let [preco (acoes/buscar-preco-atual (:ticker transacao))]
        (if (nil? preco)
          (como-json {:sucesso false :mensagem "Acao nao encontrada."} 404)
          (como-json {:sucesso true
                      :transacao (db/registrar
                                  (transacoes/completar-transacao transacao preco))}
                     201))))))

(defroutes app-routes
  (GET "/" []
    "Gerenciador de Carteira de Ações funcionando!")

  (GET "/acoes/:ticker" [ticker]
    (acao-como-json ticker))

  (GET "/saldo" []
    (saldo-como-json))

  (GET "/transacoes" {filtros :params}
  (extrato-como-json filtros))

  (POST "/compras" requisicao
    (registrar-como-json :compra (:body requisicao)))

  (POST "/vendas" requisicao
    (registrar-como-json :venda (:body requisicao)))

  (route/not-found "Recurso não encontrado"))

(def app
  (-> (wrap-defaults app-routes api-defaults)
      (wrap-json-body {:keywords? true})))