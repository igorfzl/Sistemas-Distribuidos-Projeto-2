package estoque.controller;

import estoque.model.ProdutoEstoque;
import estoque.service.EstoqueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @GetMapping("/estoque")
    public List<ProdutoEstoque> listar() {
        return estoqueService.listar();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servico", "estoque-service");
    }
}
