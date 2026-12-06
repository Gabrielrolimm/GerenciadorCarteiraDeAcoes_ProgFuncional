(ns gcamg.transacoes
  (:require [clojure.string :as string]))

(def transacoes (atom '()))

(defn listar-transacoes []
  @transacoes)


(defn calcular-qnt-acoes [ticker]
  (reduce +
          (map (fn [transacao]
                 (if (= (:tipo transacao) :compra)
                   (:quantidade transacao)
                   (- (:quantidade transacao))))
               (filter #(= (:ticker %) ticker)
                       @transacoes))))


(defn calcular-saldo-carteira []
  (let [tickers (set (map :ticker @transacoes))]
    (into {}
          (map (fn [ticker]
                 [ticker (calcular-qnt-acoes ticker)])
               tickers))))

(defn calcular-valor-total-carteira [precos]
  (reduce +
          (map (fn [[ticker quantidade]]
                 (* quantidade (get precos ticker 0)))
               (calcular-saldo-carteira))))

(defn pode-vender? [ticker quantidade]
  (and
   (pos? quantidade)
   (>= (calcular-qnt-acoes ticker) quantidade)))



(defn registrar-transacao [transacao]
  (let [ticker (:ticker transacao)
        tipo (:tipo transacao)
        quantidade (:quantidade transacao)]
    (cond
      ;;verifica se o ticker é uma string não vazia
       (not (and (string? ticker)
                (not (clojure.string/blank? ticker))))
      (println "Erro: ticker invalido.")
      
      ;;verifica a quantidade é numerica e positiva
      (not (number? quantidade))
      (println "Erro: quantidade deve ser um numero.")

      (not (pos? quantidade))
      (println "Erro: a quantidade deve ser positiva.")

      ;;verifica se o tipo é compra ou venda
      (= tipo :compra)
      (swap! transacoes conj
             (assoc transacao :data (java.util.Date.)))

      (= tipo :venda)
      (if (pode-vender? ticker quantidade) 
        (swap! transacoes conj
               (assoc transacao :data (java.util.Date.)))
        (println "Erro: quantidade insuficiente de acoes."))

      :else
      (println "Erro: tipo de transacao invalido."))))


(defn listar-transacoes-periodo [data-inicial data-final]
  (filter (fn [transacao]
              (and
               (not (.before (:data transacao) data-inicial))
               (not (.after (:data transacao) data-final))))
            @transacoes))