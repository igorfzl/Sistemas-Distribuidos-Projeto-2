package gerenciador.service;

import common.config.RabbitNames;
import common.event.CompraConcluidaEvent;
import common.event.CompraCriadaEvent;
import common.event.EmailEvent;
import common.event.EntregaSolicitadaEvent;
import common.model.Compra;
import common.model.CompraStatus;
import gerenciador.repository.CompraRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class GerenciadorEventosService {

    private static final Logger log = LoggerFactory.getLogger(GerenciadorEventosService.class);

    private final CompraRepository compraRepository;
    private final RabbitTemplate rabbitTemplate;

    public GerenciadorEventosService(CompraRepository compraRepository, RabbitTemplate rabbitTemplate) {
        this.compraRepository = compraRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public void concluirCompra(CompraConcluidaEvent evento) {
        Compra compra = compraRepository.findById(evento.compraId()).orElse(null);
        if (compra == null) {
            log.warn("Compra {} nao encontrada no MongoDB para conclusao.", evento.compraId());
            return;
        }
        if (compra.getStatus() == CompraStatus.CONCLUIDA) {
            log.info("Compra {} ja esta concluida. Evento duplicado ignorado.", evento.compraId());
            return;
        }
        if (compra.getStatus() == CompraStatus.PAGAMENTO_FALHOU) {
            log.warn("Compra {} esta com pagamento recusado; conclusao ignorada.", evento.compraId());
            return;
        }

        String codigoRastreio = gerarCodigoRastreio();

        compra.setStatus(CompraStatus.CONCLUIDA);
        compra.setNumeroNota(evento.numeroNota());
        compra.setChaveAcesso(evento.chaveAcesso());
        compra.setCodigoRastreio(codigoRastreio);
        compra.setAtualizadoEm(Instant.now());
        compraRepository.save(compra);

        log.info("Status da compra {} atualizado para CONCLUIDA.", evento.compraId());

        rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.RK_EMAIL,
                emailNotaFiscal(compra));

        EntregaSolicitadaEvent entrega = new EntregaSolicitadaEvent(
                UUID.randomUUID().toString(),
                compra.getId(),
                compra.getEmail(),
                compra.getValorTotal(),
                compra.getNumeroNota(),
                compra.getChaveAcesso(),
                compra.getItens(),
                compra.getEndereco(),
                codigoRastreio,
                Instant.now());

        rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.RK_ENTREGA, entrega);
        log.info("Solicitacao de entrega publicada para a compra {}.", compra.getId());
    }

    public void tratarFalhaPagamento(CompraCriadaEvent evento) {
        Compra compra = compraRepository.findById(evento.compraId()).orElse(null);
        if (compra == null) {
            log.warn("Compra {} nao encontrada no MongoDB para tratar a DLQ.", evento.compraId());
            return;
        }
        if (compra.getStatus() != CompraStatus.AGUARDANDO_PAGAMENTO) {
            log.info("Compra {} ja possui status {}. Mensagem da DLQ ignorada.",
                    evento.compraId(), compra.getStatus());
            return;
        }

        compra.setStatus(CompraStatus.PAGAMENTO_FALHOU);
        compra.setMotivoFalha("Pagamento recusado: a mensagem foi enviada para a DLQ ("
                + RabbitNames.FILA_PAGAMENTO_DLQ + ").");
        compra.setAtualizadoEm(Instant.now());
        compraRepository.save(compra);

        log.warn("Status da compra {} atualizado para PAGAMENTO_FALHOU apos DLQ.", evento.compraId());

        String corpo = "Nao foi possivel processar o pagamento do pedido " + compra.getId() + ".\n"
                + "Valor informado: R$ " + compra.getValorTotal() + "\n"
                + "A mensagem foi encaminhada para a DLQ e o pedido foi cancelado.";

        rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.RK_EMAIL,
                new EmailEvent(
                        UUID.randomUUID().toString(),
                        compra.getId(),
                        compra.getEmail(),
                        "Pagamento recusado - Pedido " + compra.getId().substring(0, 8),
                        corpo,
                        "RESULTADO_PAGAMENTO",
                        Instant.now()));
    }

    private EmailEvent emailNotaFiscal(Compra compra) {
        String corpo = "A nota fiscal do pedido " + compra.getId() + " foi emitida.\n"
                + "Numero: " + compra.getNumeroNota() + "\n"
                + "Chave de acesso: " + compra.getChaveAcesso() + "\n"
                + "Valor total: R$ " + compra.getValorTotal();

        return new EmailEvent(
                UUID.randomUUID().toString(),
                compra.getId(),
                compra.getEmail(),
                "Nota fiscal gerada - Pedido " + compra.getId().substring(0, 8),
                corpo,
                "NOTA_FISCAL",
                Instant.now());
    }

    private String gerarCodigoRastreio() {
        return "BR" + UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 11)
                .toUpperCase(Locale.ROOT);
    }
}
