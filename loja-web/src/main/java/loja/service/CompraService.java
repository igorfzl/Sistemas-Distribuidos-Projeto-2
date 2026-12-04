package loja.service;

import common.event.Endereco;
import common.event.ItemCompra;
import common.model.Compra;
import common.model.CompraStatus;
import loja.client.CepClient;
import loja.client.ProdutoClient;
import loja.dto.CepView;
import loja.dto.CompraForm;
import loja.dto.ProdutoView;
import loja.repository.CompraRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CompraService {

    private static final Logger log = LoggerFactory.getLogger(CompraService.class);

    private final ProdutoClient produtoClient;
    private final CepClient cepClient;
    private final CompraRepository compraRepository;

    public CompraService(ProdutoClient produtoClient, CepClient cepClient, CompraRepository compraRepository) {
        this.produtoClient = produtoClient;
        this.cepClient = cepClient;
        this.compraRepository = compraRepository;
    }

    public Compra criar(CompraForm form) {
        if (form.getProdutosIds() == null || form.getProdutosIds().isEmpty()) {
            throw new IllegalArgumentException("Selecione pelo menos um produto.");
        }
        if (form.getEmail() == null || form.getEmail().isBlank()) {
            throw new IllegalArgumentException("Informe o e-mail para envio das notificacoes.");
        }
        if (form.getNumeroCartao() == null || form.getNumeroCartao().isBlank()) {
            throw new IllegalArgumentException("Informe o numero do cartao.");
        }
        if (form.getNumeroEndereco() == null || form.getNumeroEndereco().isBlank()) {
            throw new IllegalArgumentException("Informe o numero do endereco.");
        }

        List<ProdutoView> catalogo = produtoClient.listar();
        Map<String, ProdutoView> porId = catalogo.stream()
                .collect(Collectors.toMap(ProdutoView::id, Function.identity()));

        List<ItemCompra> itens = new ArrayList<>();
        for (String produtoId : new LinkedHashSet<>(form.getProdutosIds())) {
            ProdutoView produto = porId.get(produtoId);
            if (produto == null) {
                throw new IllegalArgumentException("Produto nao encontrado: " + produtoId);
            }
            itens.add(new ItemCompra(produto.id(), produto.nome(), produto.preco(), 1));
        }

        double totalCalculado = itens.stream()
                .mapToDouble(item -> item.getPreco() * item.getQuantidade())
                .sum();
        double total = aplicarValorSimulado(form.getValorSimulado(), totalCalculado);

        CepView cep = buscarCep(form.getCep());
        Endereco endereco = new Endereco(
                cep.cep(),
                cep.logradouro(),
                cep.bairro(),
                cep.cidade(),
                cep.estado(),
                form.getNumeroEndereco());

        Compra compra = new Compra();
        compra.setId(UUID.randomUUID().toString());
        compra.setEmail(form.getEmail());
        compra.setItens(itens);
        compra.setValorTotal(total);
        compra.setEndereco(endereco);
        compra.setNumeroCartao(form.getNumeroCartao());
        compra.setStatus(CompraStatus.AGUARDANDO_PAGAMENTO);
        compra.setEventoPublicado(false);
        compra.setCriadoEm(Instant.now());
        compra.setAtualizadoEm(Instant.now());

        Compra salva = compraRepository.save(compra);
        log.info("Compra {} gravada no MongoDB (valor={}). Aguardando evento do change stream.",
                salva.getId(), salva.getValorTotal());
        return salva;
    }

    private CepView buscarCep(String cep) {
        if (cep == null || cep.isBlank()) {
            throw new IllegalArgumentException("Informe o CEP.");
        }
        CepView endereco = cepClient.buscar(cep);
        if (endereco == null) {
            throw new IllegalArgumentException("CEP nao encontrado na base: " + cep);
        }
        return endereco;
    }

    private double aplicarValorSimulado(String valorSimulado, double totalCalculado) {
        if (valorSimulado == null || valorSimulado.isBlank()) {
            return totalCalculado;
        }
        try {
            String normalizado = valorSimulado.trim()
                    .replace("R$", "")
                    .replace(" ", "");

            if (normalizado.contains(",")) {
                normalizado = normalizado.replace(".", "").replace(",", ".");
            }

            double valor = Double.parseDouble(normalizado);
            if (!Double.isFinite(valor)) {
                throw new NumberFormatException();
            }

            log.warn("Valor total sobrescrito para simulacao: {}", valor);
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor simulado invalido: " + valorSimulado);
        }
    }

    public Compra buscar(String id) {
        return compraRepository.findById(id).orElse(null);
    }
}
