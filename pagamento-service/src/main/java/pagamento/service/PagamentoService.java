package pagamento.service;

import common.config.RabbitNames;
import common.event.CompraCriadaEvent;
import common.event.EmailEvent;
import common.event.PagamentoAprovadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import pagamento.exception.PagamentoRecusadoException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class PagamentoService {

    private static final Logger log = LoggerFactory.getLogger(PagamentoService.class);

    private final RabbitTemplate rabbitTemplate;
    private final List<PagamentoProcessado> processados = new CopyOnWriteArrayList<>();

    public PagamentoService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void processar(CompraCriadaEvent compra) {
        log.info("Processando pagamento da compra {} no valor de R$ {}",
                compra.compraId(), compra.valorTotal());

        if (compra.valorTotal() == null || compra.valorTotal() < 0) {
            throw new PagamentoRecusadoException(
                    "Pagamento recusado: valor invalido para a compra " + compra.compraId()
                            + " (R$ " + compra.valorTotal() + ")");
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

        processados.add(new PagamentoProcessado(
                compra.compraId(), "APROVADO", codigoTransacao, compra.valorTotal(), Instant.now()));

        log.info("Pagamento aprovado para a compra {}. Transacao {}. Eventos publicados.",
                compra.compraId(), codigoTransacao);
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

    public List<PagamentoProcessado> listar() {
        return List.copyOf(processados);
    }

    public record PagamentoProcessado(
            String compraId,
            String status,
            String codigoTransacao,
            Double valor,
            Instant processadoEm
    ) {
    }
}
