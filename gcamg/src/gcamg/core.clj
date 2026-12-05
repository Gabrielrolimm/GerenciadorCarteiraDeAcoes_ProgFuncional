(ns gcamg.core
  (:require [gcamg.transacoes :as transacoes])
   (:gen-class))
  
  (defn -main [& args]
  
    (transacoes/registrar-transacao
     {:tipo :compra
      :ticker "PETR4"
      :quantidade 10})
  
    (transacoes/registrar-transacao
     {:tipo :venda
      :ticker "VALE3"
      :quantidade 5})
  
    (println (transacoes/listar-transacoes))
    (println "Pode vender 5 PETR4?"
             (transacoes/pode-vender? "PETR4" 5))
  
    (println "Pode vender 15 PETR4?"
             (transacoes/pode-vender? "PETR4" 15)))
  
