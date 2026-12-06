(ns gcamg.core
  (:require [gcamg.transacoes :as transacoes]
            [gcamg.acoes :as acoes])
  (:gen-class))
  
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
  (println "Saldo da carteira:")
  (println (transacoes/calcular-saldo-carteira))
  (println "Valor total da carteira:")
 (println
  (transacoes/calcular-valor-total-carteira
   {"PETR4" 40.0}))
    (println "Preço atual de PETR4:")
    (println (acoes/buscar-preco-atual "PETR4"))
    (println (transacoes/listar-transacoes))
    
    (let [saldo (transacoes/calcular-saldo-carteira)
          tickers (keys saldo)
          precos (acoes/buscar-precos-carteira tickers)
          valor-total (transacoes/calcular-valor-total-carteira precos)]
    
      (println "Quantidade de ações:")
      (println saldo)
    
      (println "Preços atuais:")
      (println precos)
    
      (println "Valor total da carteira:")
      (println valor-total)))