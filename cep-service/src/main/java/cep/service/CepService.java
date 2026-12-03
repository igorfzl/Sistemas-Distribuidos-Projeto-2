package cep.service;

import cep.model.Endereco;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CepService {

    private static final Logger log = LoggerFactory.getLogger(CepService.class);

    private final Map<String, Endereco> enderecos = new LinkedHashMap<>();

    public CepService(@Value("${app.data.dir:./data}") String dataDir, ObjectMapper objectMapper) {
        Path arquivo = Path.of(dataDir, "enderecos.json");
        try {
            List<Endereco> lista = objectMapper.readValue(Files.readString(arquivo),
                    new TypeReference<List<Endereco>>() {
                    });
            for (Endereco endereco : lista) {
                enderecos.putIfAbsent(normalizar(endereco.getCep()), endereco);
            }
            log.info("Base de CEPs carregada de {} ({} enderecos)", arquivo.toAbsolutePath(), enderecos.size());
        } catch (IOException e) {
            throw new IllegalStateException("Nao foi possivel ler o arquivo de enderecos: " + arquivo.toAbsolutePath(), e);
        }
    }

    public Optional<Endereco> buscar(String cep) {
        return Optional.ofNullable(enderecos.get(normalizar(cep)));
    }

    public List<Endereco> listar() {
        return List.copyOf(enderecos.values());
    }

    private String normalizar(String cep) {
        return cep == null ? "" : cep.replaceAll("\\D", "");
    }
}
