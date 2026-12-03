package produtos.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import produtos.model.Produto;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@Service
public class ProdutoService {

    private static final Logger log = LoggerFactory.getLogger(ProdutoService.class);

    private final List<Produto> produtos;

    public ProdutoService(@Value("${app.data.dir:./data}") String dataDir, ObjectMapper objectMapper) {
        Path arquivo = Path.of(dataDir, "produtos.json");
        try {
            this.produtos = objectMapper.readValue(Files.readString(arquivo), new TypeReference<List<Produto>>() {
            });
            log.info("Catalogo carregado de {} ({} produtos)", arquivo.toAbsolutePath(), produtos.size());
        } catch (IOException e) {
            throw new IllegalStateException("Nao foi possivel ler o arquivo de produtos: " + arquivo.toAbsolutePath(), e);
        }
    }

    public List<Produto> listar() {
        return produtos;
    }

    public Optional<Produto> buscar(String id) {
        return produtos.stream().filter(p -> p.getId().equalsIgnoreCase(id)).findFirst();
    }
}
