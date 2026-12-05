
(ns gcamg.transacoes)

(def transacoes (atom '()))

(defn registrar-transacao [transacao]
  (swap! transacoes conj transacao))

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

(defn pode-vender? [ticker quantidade]
  (and
   (pos? quantidade)
   (>= (calcular-qnt-acoes ticker) quantidade)))


