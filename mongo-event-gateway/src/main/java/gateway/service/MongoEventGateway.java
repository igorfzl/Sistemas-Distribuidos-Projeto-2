package gateway.service;

import com.mongodb.client.MongoChangeStreamCursor;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.changestream.ChangeStreamDocument;
import common.config.RabbitNames;
import common.event.CompraCriadaEvent;
import common.event.EmailEvent;
import common.model.Compra;
import common.model.CompraStatus;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class MongoEventGateway {

    private static final Logger log = LoggerFactory.getLogger(MongoEventGateway.class);
    private static final String COLECAO = "compras";

    private final MongoTemplate mongoTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final AtomicBoolean executando = new AtomicBoolean(true);
    private final AtomicLong eventosPublicados = new AtomicLong();
    private final AtomicReference<Instant> ultimoEvento = new AtomicReference<>();

    public MongoEventGateway(MongoTemplate mongoTemplate, RabbitTemplate rabbitTemplate) {
        this.mongoTemplate = mongoTemplate;
        this.rabbitTemplate = rabbitTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void iniciar() {
        Thread thread = new Thread(this::observar, "mongo-change-stream");
        thread.setDaemon(true);
        thread.start();
    }

    private void observar() {
        while (executando.get()) {
            try {
                MongoCollection<Document> colecao = mongoTemplate.getCollection(COLECAO);
                List<Bson> pipeline = List.of(
                        Aggregates.match(Filters.eq("operationType", "insert")));

                try (MongoChangeStreamCursor<ChangeStreamDocument<Document>> cursor =
                             colecao.watch(pipeline).cursor()) {
                    log.info("Change stream iniciado na colecao '{}'.", COLECAO);

                    publicarPendentes();

                    while (executando.get()) {
                        ChangeStreamDocument<Document> change = cursor.next();
                        Document documento = change.getFullDocument();
                        if (documento != null) {
                            Compra compra = mongoTemplate.getConverter().read(Compra.class, documento);
                            publicar(compra);
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("Change stream interrompido ({}). Nova tentativa em 5s.", e.getMessage());
                dormir(5000);
            }
        }
    }

    @Scheduled(fixedDelay = 15000)
    public void publicarPendentes() {
        Query query = Query.query(Criteria.where("status").is(CompraStatus.AGUARDANDO_PAGAMENTO)
                .and("eventoPublicado").ne(true));

        for (Compra compra : mongoTemplate.find(query, Compra.class)) {
            publicar(compra);
        }
    }

    private void publicar(Compra compra) {
        if (compra == null || compra.getId() == null) {
            return;
        }

        Query claim = Query.query(Criteria.where("_id").is(compra.getId())
                .and("eventoPublicado").ne(true));
        Update marcarPublicado = new Update().set("eventoPublicado", true);

        if (mongoTemplate.updateFirst(claim, marcarPublicado, Compra.class).getModifiedCount() == 0) {
            return;
        }

        try {
            CompraCriadaEvent evento = new CompraCriadaEvent(
                    UUID.randomUUID().toString(),
                    compra.getId(),
                    compra.getEmail(),
                    compra.getValorTotal(),
                    compra.getItens(),
                    compra.getEndereco(),
                    compra.getNumeroCartao(),
                    compra.getCriadoEm());

            rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.RK_PAGAMENTO, evento);
            rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.RK_EMAIL,
                    emailConfirmacao(compra));

            eventosPublicados.incrementAndGet();
            ultimoEvento.set(Instant.now());
            log.info("Evento da compra {} publicado em {}.", compra.getId(), RabbitNames.FILA_PAGAMENTO);
        } catch (Exception e) {
            log.error("Falha ao publicar evento da compra {}: {}", compra.getId(), e.getMessage());
            mongoTemplate.updateFirst(
                    Query.query(Criteria.where("_id").is(compra.getId())),
                    new Update().set("eventoPublicado", false),
                    Compra.class);
        }
    }

    private EmailEvent emailConfirmacao(Compra compra) {
        String resumo = compra.getItens().stream()
                .map(item -> item.getQuantidade() + "x " + item.getNome())
                .reduce((a, b) -> a + ", " + b)
                .orElse("itens do pedido");

        String corpo = "Recebemos o seu pedido " + compra.getId() + ".\n"
                + "Itens: " + resumo + "\n"
                + "Valor total: R$ " + compra.getValorTotal() + "\n"
                + "O pagamento sera processado em instantes.";

        return new EmailEvent(
                UUID.randomUUID().toString(),
                compra.getId(),
                compra.getEmail(),
                "Confirmacao de compra - Pedido " + compra.getId().substring(0, 8),
                corpo,
                "CONFIRMACAO_COMPRA",
                Instant.now());
    }

    public long getEventosPublicados() {
        return eventosPublicados.get();
    }

    public Instant getUltimoEvento() {
        return ultimoEvento.get();
    }

    private void dormir(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
