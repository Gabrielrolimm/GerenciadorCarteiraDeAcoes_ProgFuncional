# Gerenciador de Carteira de Ações (gcamg)

Aplicação em Clojure composta por:

- **Back-end** (`gcamg.core`, `gcamg.transacoes`, `gcamg.db`, `gcamg.acoes`):
  API HTTP com Compojure/Ring que troca dados em JSON, guarda as transações
  em memória (átomo com uma lista de mapas) e consulta cotações na API
  externa [brapi](https://brapi.dev).
- **Front-end** (`gcamg.frontend`): interface de linha de comando que
  funciona como cliente da API, via HTTP e JSON.

## Como executar

1. Defina a chave da brapi como variável de ambiente:

   ```bash
   export BRAPI_API_KEY="sua-chave-aqui"
   ```

2. Na pasta do projeto, rode:

   ```bash
   lein run
   ```

   Esse comando sobe a API na porta 3000 e abre o menu no mesmo terminal.
   Ao escolher a opção 0 (Sair), a API é encerrada junto.

## Operações do menu

| Opção | Operação | Rota da API |
|---|---|---|
| 1 | Consultar dados de uma ação | `GET /acoes/:ticker` |
| 2 | Registrar compra | `POST /compras` |
| 3 | Registrar venda | `POST /vendas` |
| 4 | Extrato de transações por período | `GET /transacoes?inicio=AAAA-MM-DD&fim=AAAA-MM-DD` |
| 5 | Saldo da carteira | `GET /saldo` |

Datas no formato `AAAA-MM-DD` (apertar Enter usa a data de hoje).

Ações para teste: PETR4, VALE3, ITUB4, MGLU3, BBAS3, WEGE3.

## Executar só a API (opcional)

```bash
lein ring server-headless
```