(ns gcamg.transacoes
  (:require [clojure.string :as string]))

(defn calcular-qnt-acoes [transacoes ticker]
  (reduce +
          (map (fn [transacao]
                 (if (= (:tipo transacao) :compra)
                   (:quantidade transacao)
                   (- (:quantidade transacao))))
               (filter #(= (:ticker %) ticker) transacoes))))

(defn calcular-saldo-carteira [transacoes]
  (into {}
        (map (fn [ticker]
               [ticker (calcular-qnt-acoes transacoes ticker)])
             (set (map :ticker transacoes)))))

(defn calcular-valor-por-acao [saldo precos]
  (into {}
        (map (fn [[ticker quantidade]]
               [ticker {:quantidade  quantidade
                        :preco-atual (get precos ticker 0)
                        :valor-total (* quantidade (get precos ticker 0))}])
             saldo)))

(defn calcular-valor-total-carteira [saldo precos]
  (reduce +
          (map (fn [[ticker quantidade]]
                 (* quantidade (get precos ticker 0)))
               saldo)))

(defn data-valida? [data]
  (and (string? data)
       (try
         (java.time.LocalDate/parse data)
         true
         (catch java.time.format.DateTimeParseException _
           false))))

;; devolve a mensagem de erro, ou nil se a transação for válida
(defn validar [transacao historico]
  (let [ticker     (:ticker transacao)
        tipo       (:tipo transacao)
        quantidade (:quantidade transacao)]
    (cond
      (or (not (string? ticker)) (string/blank? ticker))
      "Ticker invalido."

      (not (number? quantidade))
      "Quantidade deve ser um numero."

      (not (pos? quantidade))
      "A quantidade deve ser positiva."

      (not (data-valida? (:data transacao)))
      "Data invalida. Use o formato AAAA-MM-DD."

      (not (contains? #{:compra :venda} tipo))
      "Tipo de transacao invalido."

      (and (= tipo :venda)
           (< (calcular-qnt-acoes historico ticker) quantidade))
      "Quantidade insuficiente de acoes."

      :else nil)))

(defn completar-transacao [transacao preco]
  (assoc transacao
         :preco preco
         :valor-total (* preco (:quantidade transacao))))

(defn transacoes-no-periodo [transacoes inicio fim]
  (sort-by :data
           (filter (fn [transacao]
                     (and (>= (compare (:data transacao) inicio) 0)
                          (<= (compare (:data transacao) fim) 0)))
                   transacoes)))