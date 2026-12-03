package pagamento.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import pagamento.service.PagamentoService;

import java.util.List;
import java.util.Map;

@RestController
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @GetMapping("/pagamentos")
    public List<PagamentoService.PagamentoProcessado> listar() {
        return pagamentoService.listar();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servico", "pagamento-service");
    }
}
