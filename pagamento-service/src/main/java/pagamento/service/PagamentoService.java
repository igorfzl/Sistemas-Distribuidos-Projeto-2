package pagamento.service;

import common.config.RabbitNames;
import common.event.CompraCriadaEvent;
import common.event.EmailEvent;
import common.event.ItemCompra;
import common.event.PagamentoAprovadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import pagamento.exception.PagamentoRecusadoException;

import java.time.Instant;
import java.util.UUID;

@Service
public class PagamentoService {

    private static final Logger log = LoggerFactory.getLogger(PagamentoService.class);

    private final RabbitTemplate rabbitTemplate;

    public PagamentoService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void processar(CompraCriadaEvent compra) {
        log.info("Processando pagamento da compra {} no valor de R$ {}",
                compra.compraId(), compra.valorTotal());

        if (compra.valorTotal() == null
                || !Double.isFinite(compra.valorTotal())
                || compra.valorTotal() < 0) {
            throw new PagamentoRecusadoException(
                    "Pagamento recusado: valor invalido para a compra " + compra.compraId()
                            + " (R$ " + compra.valorTotal() + ")");
        }

        double totalEsperado = calcularTotalEsperado(compra);
        if (compra.valorTotal() + 0.01 < totalEsperado) {
            throw new PagamentoRecusadoException(
                    "Pagamento recusado: valor pago (R$ " + compra.valorTotal()
                            + ") insuficiente para a compra " + compra.compraId()
                            + " (total esperado R$ " + totalEsperado + ")");
        }

        String codigoTransacao = UUID.randomUUID().toString();
        PagamentoAprovadoEvent aprovado = new PagamentoAprovadoEvent(
                UUID.randomUUID().toString(),
                compra.compraId(),
                compra.email(),
                compra.valorTotal(),
                codigoTransacao,
                compra.itens(),
                compra.endereco(),
                Instant.now());

        rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.RK_EMAIL,
                emailResultado(compra, codigoTransacao));

        rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.RK_FISCAL, aprovado);

        log.info("Pagamento aprovado para a compra {}. Transacao {}. Eventos publicados.",
                compra.compraId(), codigoTransacao);
    }

    private double calcularTotalEsperado(CompraCriadaEvent compra) {
        if (compra.itens() == null) {
            return 0.0;
        }

        double total = 0.0;
        for (ItemCompra item : compra.itens()) {
            if (item.getPreco() == null || item.getQuantidade() == null) {
                continue;
            }
            total += item.getPreco() * item.getQuantidade();
        }
        return total;
    }

    private EmailEvent emailResultado(CompraCriadaEvent compra, String codigoTransacao) {
        String corpo = "O pagamento do pedido " + compra.compraId() + " foi APROVADO.\n"
                + "Valor: R$ " + compra.valorTotal() + "\n"
                + "Codigo da transacao: " + codigoTransacao;

        return new EmailEvent(
                UUID.randomUUID().toString(),
                compra.compraId(),
                compra.email(),
                "Pagamento aprovado - Pedido " + compra.compraId().substring(0, 8),
                corpo,
                "RESULTADO_PAGAMENTO",
                Instant.now());
    }
}
