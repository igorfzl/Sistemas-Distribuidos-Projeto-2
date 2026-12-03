package gerenciador.listener;

import common.config.RabbitNames;
import common.event.CompraConcluidaEvent;
import common.event.CompraCriadaEvent;
import gerenciador.service.GerenciadorEventosService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class GerenciadorListener {

    private final GerenciadorEventosService service;

    public GerenciadorListener(GerenciadorEventosService service) {
        this.service = service;
    }

    @RabbitListener(queues = RabbitNames.FILA_COMPRA_CONCLUIDA)
    public void consumirCompraConcluida(CompraConcluidaEvent evento) {
        service.concluirCompra(evento);
    }

    @RabbitListener(queues = RabbitNames.FILA_PAGAMENTO_DLQ)
    public void consumirDlqPagamento(CompraCriadaEvent evento) {
        service.tratarFalhaPagamento(evento);
    }
}
