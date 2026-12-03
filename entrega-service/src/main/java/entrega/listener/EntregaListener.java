package entrega.listener;

import common.config.RabbitNames;
import common.event.EntregaSolicitadaEvent;
import entrega.service.EntregaService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EntregaListener {

    private final EntregaService entregaService;

    public EntregaListener(EntregaService entregaService) {
        this.entregaService = entregaService;
    }

    @RabbitListener(queues = RabbitNames.FILA_ENTREGA)
    public void consumir(EntregaSolicitadaEvent solicitacao) {
        entregaService.registrar(solicitacao);
    }
}
