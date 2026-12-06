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
      ;; verifica se o ticker é uma string não vazia
      (not (and (string? ticker)
                (not (clojure.string/blank? ticker))))
      {:sucesso false
       :mensagem "Ticker invalido."}

      ;; verifica se a quantidade é numérica
      (not (number? quantidade))
      {:sucesso false
       :mensagem "Quantidade deve ser um numero."}

      ;; verifica se a quantidade é positiva
      (not (pos? quantidade))
      {:sucesso false
       :mensagem "A quantidade deve ser positiva."}

      ;; registra uma compra
      (= tipo :compra)
      (do
        (swap! transacoes conj
               (assoc transacao :data (java.util.Date.)))
        {:sucesso true
         :mensagem "Compra registrada com sucesso!"})

      ;; registra uma venda
      (= tipo :venda)
      (if (pode-vender? ticker quantidade)
        (do
          (swap! transacoes conj
                 (assoc transacao :data (java.util.Date.)))
          {:sucesso true
           :mensagem "Venda registrada com sucesso!"})
        {:sucesso false
         :mensagem "Quantidade insuficiente de acoes."})

      ;; tipo inválido
      :else
      {:sucesso false
       :mensagem "Tipo de transacao invalido."})))


(defn listar-transacoes-periodo [data-inicial data-final]
  (filter (fn [transacao]
              (and
               (not (.before (:data transacao) data-inicial))
               (not (.after (:data transacao) data-final))))
            @transacoes))

(defn calcular-valor-por-acao [precos]
  (into {}
        (map (fn [[ticker quantidade]]
               [ticker
                {:quantidade quantidade
                 :preco-atual (get precos ticker 0)
                 :valor-total (* quantidade
                                 (get precos ticker 0))}])
             (calcular-saldo-carteira))))
