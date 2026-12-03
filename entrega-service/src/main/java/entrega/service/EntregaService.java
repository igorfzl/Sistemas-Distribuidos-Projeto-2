package entrega.service;

import common.config.RabbitNames;
import common.event.EmailEvent;
import common.event.EntregaSolicitadaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class EntregaService {

    private static final Logger log = LoggerFactory.getLogger(EntregaService.class);
    private static final int DIAS_ESTIMADOS = 5;

    private final RabbitTemplate rabbitTemplate;
    private final List<Entrega> entregas = new CopyOnWriteArrayList<>();

    public EntregaService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void registrar(EntregaSolicitadaEvent solicitacao) {
        String codigoRastreio = solicitacao.codigoRastreio();

        entregas.add(new Entrega(
                solicitacao.compraId(),
                codigoRastreio,
                "AGUARDANDO_COLETA",
                DIAS_ESTIMADOS,
                Instant.now()));

        String corpo = "A sua encomenda do pedido " + solicitacao.compraId()
                + " foi disponibilizada para entrega.\n"
                + "Codigo de rastreio: " + codigoRastreio + "\n"
                + "Prazo estimado: " + DIAS_ESTIMADOS + " dias uteis.\n"
                + "Endereco: " + solicitacao.endereco();

        rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.RK_EMAIL,
                new EmailEvent(
                        UUID.randomUUID().toString(),
                        solicitacao.compraId(),
                        solicitacao.email(),
                        "Pedido enviado - Pedido " + solicitacao.compraId().substring(0, 8),
                        corpo,
                        "DADOS_ENTREGA",
                        Instant.now()));

        log.info("Entrega registrada para a compra {}. Rastreio {}. E-mail publicado.",
                solicitacao.compraId(), codigoRastreio);
    }

    public List<Entrega> listar() {
        return List.copyOf(entregas);
    }

    public record Entrega(
            String compraId,
            String codigoRastreio,
            String status,
            Integer diasEstimados,
            Instant registradaEm
    ) {
    }
}
