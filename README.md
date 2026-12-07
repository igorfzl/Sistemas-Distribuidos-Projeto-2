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


## Arquitetura

- **Coreografia:** a Loja Web grava a compra no MongoDB; o `mongo-event-gateway` observa o change stream e publica os eventos no RabbitMQ. Pagamento, fiscal, estoque e entrega reagem e publicam o próximo evento.
- **Orquestração:** o `gerenciador-eventos` centraliza a conclusão. Ao receber `fila.compra.concluida`, atualiza o status, publica o e-mail da nota fiscal e solicita a entrega. Ao receber a DLQ, marca `PAGAMENTO_FALHOU` e envia o e-mail de recusa.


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

## Regras de pagamento

- O valor pago é comparado ao total do carrinho (soma de preço × quantidade).
- Valor negativo, inválido ou menor que o total é recusado.
- Após as tentativas, a mensagem vai para `fila.pagamento.dlq` e o status vira `PAGAMENTO_FALHOU`.

Executar:
```bash
docker compose up -d --build
```

Acesse:
- Loja: http://localhost:8080
- RabbitMQ: http://localhost:15672 (guest/guest)
- Compras: http://localhost:8088/compras
- E-mails: http://localhost:8083/emails


```bash
docker compose down -v
```
