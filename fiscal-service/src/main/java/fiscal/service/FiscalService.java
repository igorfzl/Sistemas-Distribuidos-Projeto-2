package fiscal.service;

import common.config.RabbitNames;
import common.event.NotaFiscalGeradaEvent;
import common.event.PagamentoAprovadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class FiscalService {

    private static final Logger log = LoggerFactory.getLogger(FiscalService.class);

    private final RabbitTemplate rabbitTemplate;
    private final List<NotaFiscal> notas = new CopyOnWriteArrayList<>();
    private final Random random = new Random();

    public FiscalService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void gerarNota(PagamentoAprovadoEvent pagamento) {
        String numeroNota = String.format("%09d", random.nextInt(1_000_000_000));
        String chaveAcesso = UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT);

        NotaFiscalGeradaEvent evento = new NotaFiscalGeradaEvent(
                UUID.randomUUID().toString(),
                pagamento.compraId(),
                pagamento.email(),
                pagamento.valorTotal(),
                numeroNota,
                chaveAcesso,
                pagamento.itens(),
                pagamento.endereco(),
                Instant.now());

        notas.add(new NotaFiscal(pagamento.compraId(), numeroNota, chaveAcesso, "AUTORIZADA", Instant.now()));

        rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.RK_ESTOQUE, evento);
        log.info("Nota fiscal {} gerada para a compra {}. Evento enviado para {}.",
                numeroNota, pagamento.compraId(), RabbitNames.FILA_ESTOQUE);
    }

    public List<NotaFiscal> listar() {
        return List.copyOf(notas);
    }

    public record NotaFiscal(
            String compraId,
            String numeroNota,
            String chaveAcesso,
            String status,
            Instant emitidaEm
    ) {
    }
}
