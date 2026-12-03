package estoque.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class EstoqueController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servico", "estoque-service");
    }
}
