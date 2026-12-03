package pagamento.listener;

import common.config.RabbitNames;
import common.event.CompraCriadaEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import pagamento.service.PagamentoService;

@Component
public class PagamentoListener {

    private final PagamentoService pagamentoService;

    public PagamentoListener(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @RabbitListener(queues = RabbitNames.FILA_PAGAMENTO)
    public void consumir(CompraCriadaEvent compra) {
        pagamentoService.processar(compra);
    }
}
