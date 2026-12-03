package fiscal.listener;

import common.config.RabbitNames;
import common.event.PagamentoAprovadoEvent;
import fiscal.service.FiscalService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class FiscalListener {

    private final FiscalService fiscalService;

    public FiscalListener(FiscalService fiscalService) {
        this.fiscalService = fiscalService;
    }

    @RabbitListener(queues = RabbitNames.FILA_FISCAL)
    public void consumir(PagamentoAprovadoEvent pagamento) {
        fiscalService.gerarNota(pagamento);
    }
}
