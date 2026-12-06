(ns gcamg.db)

(def registros (atom '()))

(defn transacoes []
  @registros)

(defn registrar [transacao]
  (swap! registros conj transacao)
  transacao)