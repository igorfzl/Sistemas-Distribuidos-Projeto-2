package estoque.listener;

import common.config.RabbitNames;
import common.event.NotaFiscalGeradaEvent;
import estoque.service.EstoqueService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EstoqueListener {

    private final EstoqueService estoqueService;

    public EstoqueListener(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @RabbitListener(queues = RabbitNames.FILA_ESTOQUE)
    public void consumir(NotaFiscalGeradaEvent nota) {
        estoqueService.baixarEstoque(nota);
    }
}
