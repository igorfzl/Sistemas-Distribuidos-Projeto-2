package loja.controller;

import common.model.Compra;
import loja.client.CepClient;
import loja.client.ProdutoClient;
import loja.dto.CepView;
import loja.dto.CompraForm;
import loja.dto.ProdutoView;
import loja.service.CompraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/")
public class LojaController {

    private static final Logger log = LoggerFactory.getLogger(LojaController.class);

    private final CompraService compraService;
    private final ProdutoClient produtoClient;
    private final CepClient cepClient;

    public LojaController(CompraService compraService, ProdutoClient produtoClient, CepClient cepClient) {
        this.compraService = compraService;
        this.produtoClient = produtoClient;
        this.cepClient = cepClient;
    }

    @GetMapping
    public String exibirLoja(Model model) {
        model.addAttribute("produtos", produtoClient.listar());
        model.addAttribute("compraForm", new CompraForm());
        return "index";
    }

    @PostMapping("/comprar")
    public String comprar(CompraForm form, Model model) {
        try {
            Compra compra = compraService.criar(form);
            return "redirect:/pedidos/" + compra.getId();
        } catch (Exception e) {
            log.warn("Nao foi possivel registrar a compra: {}", e.getMessage());
            model.addAttribute("erro", e.getMessage());
            model.addAttribute("produtos", produtoClient.listar());
            model.addAttribute("compraForm", form);
            return "index";
        }
    }

    @GetMapping("/pedidos/{id}")
    public String pedido(@PathVariable String id, Model model) {
        Compra compra = compraService.buscar(id);
        if (compra == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Compra nao encontrada");
        }
        model.addAttribute("compra", compra);
        return "pedido";
    }

    @GetMapping("/api/pedidos/{id}")
    @ResponseBody
    public ResponseEntity<Compra> apiPedido(@PathVariable String id) {
        Compra compra = compraService.buscar(id);
        return compra == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(compra);
    }

    @GetMapping("/api/cep/{cep}")
    @ResponseBody
    public ResponseEntity<CepView> apiCep(@PathVariable String cep) {
        try {
            CepView endereco = cepClient.buscar(cep);
            return endereco == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(endereco);
        } catch (Exception e) {
            log.warn("CEP {} nao encontrado: {}", cep, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}
