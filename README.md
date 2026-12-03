# Projeto 2 — E-commerce com RabbitMQ e MongoDB

Trabalho 2 de Arquitetura de Sistemas Distribuídos 

## Serviços

| Serviço | Porta | Função |
|---|---|---|
| loja-web | 8080 | Catálogo, carrinho e gravação da compra |
| produtos-service | 8082 | Produtos de `data/produtos.json` |
| cep-service | 8081 | Endereços de `data/enderecos.json` |
| mongo-event-gateway | 8089 | Change stream do MongoDB → RabbitMQ |
| pagamento-service | 8086 | Processa o pagamento (DLQ em caso de falha) |
| fiscal-service | 8085 | Gera a nota fiscal |
| estoque-service | 8087 | Baixa o estoque |
| email-service | 8083 | Envia os e-mails (simulados) |
| entrega-service | 8084 | Registra a entrega |
| gerenciador-eventos | 8088 | Atualiza o status da compra |

## Fluxo

1. A Loja consulta os produtos e o CEP por HTTP.
2. A compra é gravada na coleção `compras` do MongoDB.
3. O gateway lê o change stream e publica o evento na fila de pagamento e o e-mail de confirmação.
4. O pagamento aprova a compra ou falha (valor negativo). Após as tentativas, a falha vai para `fila.pagamento.dlq`.
5. O fiscal gera a nota fiscal e o estoque baixa os produtos.
6. A compra concluída vai para o Gerenciador, que atualiza o status, envia o e-mail da nota e solicita a entrega.
7. A entrega envia o e-mail com o código de rastreio.
8. O Gerenciador também consome a DLQ e marca a compra como `PAGAMENTO_FALHOU`.

Status possíveis: `AGUARDANDO_PAGAMENTO`, `PAGAMENTO_FALHOU` e `CONCLUIDA`.

## Filas

| Fila | Conteúdo |
|---|---|
| `fila.pagamento` | Compra criada |
| `fila.pagamento.dlq` | Pagamento que falhou |
| `fila.fiscal` | Pagamento aprovado |
| `fila.estoque` | Nota fiscal gerada |
| `fila.compra.concluida` | Estoque baixado |
| `fila.entrega` | Solicitação de entrega |
| `fila.email` | E-mails do fluxo |

Executar:

```bash
docker compose up -d --build
```

Acesse:

- Loja: http://localhost:8080
- RabbitMQ: http://localhost:15672 (guest/guest)
- Compras: http://localhost:8088/compras
- E-mails: http://localhost:8083/emails

## Como testar

**Sucesso:** selecione produtos, informe um CEP da base (ex.: `69088-020`), número, cartão e e-mail. O status final será `CONCLUIDA`.

**Falha:** preencha o campo "Valor total simulado" com um valor negativo (ex.: `-1,00`). O status final será `PAGAMENTO_FALHOU` e nenhuma nota fiscal será gerada.

Também é possível rodar:

```bash
powershell -ExecutionPolicy Bypass -File scripts/demo.ps1
```

## Dados

`data/produtos.json` e `data/enderecos.json` são os arquivos originais da atividade e são montados somente leitura nos containers.

O MongoDB sobe como replica set (`rs0`) porque change streams não funcionam em instância isolada.

Para limpar tudo:

```bash
docker compose down -v
```
