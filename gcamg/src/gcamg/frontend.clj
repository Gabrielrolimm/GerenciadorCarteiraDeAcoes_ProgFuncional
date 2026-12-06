(ns gcamg.frontend
  (:require [clj-http.client :as http]
            [cheshire.core :as json]
            [clojure.string :as string])
  (:gen-class))

;; Endereço da API (back-end). Ela precisa estar rodando em outro
;; terminal com: lein ring server-headless
(def url-base "http://localhost:3000")

;; ============================================================
;; Comunicação com a API (HTTP + JSON)
;; ============================================================

(defn chamar-api
  "Faz uma requisição HTTP à API e devolve {:status ... :corpo ...}.
   O corpo da resposta já vem convertido de JSON para mapa."
  [metodo caminho opcoes]
  (try
    (let [resposta (http/request
                    (merge {:method           metodo
                            :url              (str url-base caminho)
                            :as               :json
                            :coerce           :always
                            :throw-exceptions false}
                           opcoes))]
      {:status (:status resposta)
       :corpo  (:body resposta)})
    (catch java.net.ConnectException _
      {:status 0
       :corpo  {:mensagem (str "Nao foi possivel conectar a API. "
                               "Ela esta rodando (lein ring server-headless)?")}})
    (catch Exception e
      {:status 0
       :corpo  {:mensagem (str "Erro ao comunicar com a API: " (.getMessage e))}})))

(defn api-get [caminho parametros]
  (chamar-api :get caminho {:query-params parametros}))

(defn api-post [caminho dados]
  (chamar-api :post caminho {:content-type :json
                             :body         (json/generate-string dados)}))

;; ============================================================
;; Formatação da saída (funções puras: recebem dados, devolvem texto)
;; ============================================================

(def linha (apply str (repeat 52 "=")))

(defn moeda [valor]
  (if (number? valor)
    (format "R$ %.2f" (double valor))
    "-"))

(defn formatar-acao [acao]
  (string/join "\n"
               [linha
                (str "  " (:codigo acao) " - " (:nome acao))
                linha
                (str "  Ultimo preco .......: " (moeda (:ultimo-preco acao)))
                (str "  Preco maximo .......: " (moeda (:preco-maximo acao)))
                (str "  Preco minimo .......: " (moeda (:preco-minimo acao)))
                (str "  Preco de abertura ..: " (moeda (:preco-abertura acao)))
                (str "  Preco de fechamento : " (moeda (:preco-fechamento acao)))
                (str "  Horario ............: " (:horario acao))
                linha]))

(defn formatar-transacao [transacao]
  (format "  %s  %-6s  %-6s  %5s x %-12s = %s"
          (:data transacao)
          (string/upper-case (str (:tipo transacao)))
          (:ticker transacao)
          (:quantidade transacao)
          (moeda (:preco transacao))
          (moeda (:valor-total transacao))))

(defn somar-por-tipo [transacoes tipo]
  (reduce + 0
          (map :valor-total
               (filter #(= tipo (:tipo %)) transacoes))))

(defn formatar-extrato [transacoes inicio fim]
  (if (empty? transacoes)
    "Nenhuma transacao encontrada nesse periodo."
    (string/join "\n"
                 (concat [linha
                          (str "  EXTRATO DE " inicio " A " fim)
                          linha]
                         (map formatar-transacao transacoes)
                         [linha
                          (str "  Transacoes ........: " (count transacoes))
                          (str "  Total comprado ....: " (moeda (somar-por-tipo transacoes "compra")))
                          (str "  Total vendido .....: " (moeda (somar-por-tipo transacoes "venda")))
                          linha]))))

(defn formatar-posicao [[ticker dados]]
  (string/join "\n"
               [(str "  Acao ..............: " (name ticker))
                (str "  Quantidade ........: " (:quantidade dados))
                (str "  Cotacao atual .....: " (moeda (:preco-atual dados)))
                (str "  Valor da posicao ..: " (moeda (:valor-total dados)))
                ""]))

(defn formatar-saldo [saldo]
  (if (empty? (:posicoes saldo))
    "Sua carteira esta vazia."
    (string/join "\n"
                 (concat [linha "  MINHA CARTEIRA" linha ""]
                         (map formatar-posicao (:posicoes saldo))
                         [linha
                          (str "  PATRIMONIO TOTAL: " (moeda (:valor-total saldo)))
                          linha]))))

;; ============================================================
;; Entrada de dados
;; ============================================================

(defn ler [mensagem]
  (print mensagem)
  (flush)
  (some-> (read-line) string/trim))

(defn ler-ticker []
  (string/upper-case (or (ler "Codigo da acao (ex: PETR4): ") "")))

;; Se o texto não for um número inteiro, envia o texto mesmo:
;; quem decide se a quantidade é válida é a API.
(defn texto->numero [texto]
  (try
    (Long/parseLong texto)
    (catch NumberFormatException _
      texto)))

(defn ler-data [mensagem]
  (let [texto (ler (str mensagem " (AAAA-MM-DD, Enter = hoje): "))]
    (if (string/blank? texto)
      (str (java.time.LocalDate/now))
      texto)))

;; ============================================================
;; Operações do menu
;; ============================================================

(defn consultar-acao []
  (let [ticker (ler-ticker)]
    (if (string/blank? ticker)
      "Informe o codigo da acao."
      (let [{:keys [status corpo]} (api-get (str "/acoes/" ticker) {})]
        (if (= status 200)
          (formatar-acao corpo)
          (str "Erro: " (:mensagem corpo)))))))

(defn registrar-transacao [caminho descricao]
  (let [ticker     (ler-ticker)
        quantidade (texto->numero (ler "Quantidade: "))
        data       (ler-data "Data da transacao")
        {:keys [status corpo]} (api-post caminho {:ticker     ticker
                                                  :quantidade quantidade
                                                  :data       data})]
    (if (= status 201)
      (string/join "\n" [(str descricao " registrada com sucesso!")
                         (formatar-transacao (:transacao corpo))])
      (str "Erro: " (:mensagem corpo)))))

(defn exibir-extrato []
  (let [inicio (ler-data "Data inicial")
        fim    (ler-data "Data final")
        {:keys [status corpo]} (api-get "/transacoes" {:inicio inicio :fim fim})]
    (if (= status 200)
      (formatar-extrato (:transacoes corpo) inicio fim)
      (str "Erro: " (:mensagem corpo)))))

(defn exibir-saldo []
  (println "Consultando cotacoes...")
  (let [{:keys [status corpo]} (api-get "/saldo" {})]
    (if (= status 200)
      (formatar-saldo corpo)
      (str "Erro: " (:mensagem corpo)))))

;; ============================================================
;; Menu
;; ============================================================

(def texto-menu
  (string/join "\n"
               [""
                linha
                "     GERENCIADOR DE CARTEIRA DE ACOES"
                linha
                "  1 - Consultar acao"
                "  2 - Registrar compra"
                "  3 - Registrar venda"
                "  4 - Extrato por periodo"
                "  5 - Saldo da carteira"
                "  0 - Sair"
                linha]))

;; Cada opção do menu aponta para a função que a executa
;; (funções guardadas num mapa, como qualquer outro valor).
(def operacoes
  {"1" consultar-acao
   "2" #(registrar-transacao "/compras" "Compra")
   "3" #(registrar-transacao "/vendas" "Venda")
   "4" exibir-extrato
   "5" exibir-saldo})

(defn executar [opcao]
  (if-let [operacao (get operacoes opcao)]
    (operacao)
    "Opcao invalida."))

;; O menu se repete por recursão de cauda (recur), sem LOOP/WHILE.
(defn menu []
  (println texto-menu)
  (let [opcao (ler "Escolha uma opcao: ")]
    (when-not (or (nil? opcao) (= opcao "0"))
      (println)
      (println (executar opcao))
      (recur))))

(defn -main [& args]
  (menu)
  (println "Ate logo!"))