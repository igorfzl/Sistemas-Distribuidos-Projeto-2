package estoque.service;

import common.config.RabbitNames;
import common.event.CompraConcluidaEvent;
import common.event.ItemCompra;
import common.event.NotaFiscalGeradaEvent;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import estoque.model.ProdutoEstoque;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class EstoqueService {

    private static final Logger log = LoggerFactory.getLogger(EstoqueService.class);

    private final RabbitTemplate rabbitTemplate;
    private final Map<String, ProdutoEstoque> produtos = new LinkedHashMap<>();

    public EstoqueService(RabbitTemplate rabbitTemplate,
                          @Value("${app.data.dir:./data}") String dataDir,
                          ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        Path arquivo = Path.of(dataDir, "produtos.json");
        try {
            List<ProdutoEstoque> lista = objectMapper.readValue(Files.readString(arquivo),
                    new TypeReference<List<ProdutoEstoque>>() {
                    });
            for (ProdutoEstoque produto : lista) {
                produtos.put(produto.getId(), produto);
            }
            log.info("Estoque carregado de {} ({} produtos)", arquivo.toAbsolutePath(), produtos.size());
        } catch (IOException e) {
            throw new IllegalStateException("Nao foi possivel ler o arquivo de estoque: " + arquivo.toAbsolutePath(), e);
        }
    }

    public synchronized void baixarEstoque(NotaFiscalGeradaEvent nota) {
        for (ItemCompra item : nota.itens()) {
            ProdutoEstoque produto = produtos.get(item.getProdutoId());
            if (produto == null) {
                log.warn("Produto {} nao encontrado no estoque.", item.getProdutoId());
                continue;
            }
            int quantidade = item.getQuantidade() == null ? 1 : item.getQuantidade();
            int novoSaldo = produto.getQuantidadeEmEstoque() - quantidade;
            if (novoSaldo < 0) {
                log.warn("Estoque insuficiente para o produto {} (saldo {}, solicitado {}).",
                        produto.getNome(), produto.getQuantidadeEmEstoque(), quantidade);
                novoSaldo = 0;
            }
            produto.setQuantidadeEmEstoque(novoSaldo);
            log.info("Baixa de estoque: produto {} agora com {} unidades.", produto.getNome(), novoSaldo);
        }

        CompraConcluidaEvent concluida = new CompraConcluidaEvent(
                UUID.randomUUID().toString(),
                nota.compraId(),
                nota.email(),
                nota.valorTotal(),
                nota.numeroNota(),
                nota.chaveAcesso(),
                nota.itens(),
                nota.endereco(),
                Instant.now());

        rabbitTemplate.convertAndSend(RabbitNames.EXCHANGE, RabbitNames.RK_COMPRA_CONCLUIDA, concluida);
        log.info("Estoque baixado. Compra {} marcada como concluida em {}.",
                nota.compraId(), RabbitNames.FILA_COMPRA_CONCLUIDA);
    }

    public synchronized List<ProdutoEstoque> listar() {
        return List.copyOf(produtos.values());
    }
}
