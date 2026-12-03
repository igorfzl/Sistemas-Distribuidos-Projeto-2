package gerenciador.controller;

import common.model.Compra;
import gerenciador.repository.CompraRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class GerenciadorController {

    private final CompraRepository compraRepository;

    public GerenciadorController(CompraRepository compraRepository) {
        this.compraRepository = compraRepository;
    }

    @GetMapping("/compras")
    public List<Compra> listar() {
        return compraRepository.findAll(Sort.by(Sort.Direction.DESC, "criadoEm"));
    }

    @GetMapping("/compras/{id}")
    public ResponseEntity<Compra> buscar(@PathVariable String id) {
        return compraRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servico", "gerenciador-eventos");
    }
}
