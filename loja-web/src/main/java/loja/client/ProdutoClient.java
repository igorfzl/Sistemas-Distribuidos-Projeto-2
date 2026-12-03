package loja.client;

import loja.dto.ProdutoView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class ProdutoClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public ProdutoClient(RestTemplate restTemplate, @Value("${app.produtos-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public List<ProdutoView> listar() {
        List<ProdutoView> produtos = restTemplate.exchange(
                baseUrl + "/produtos",
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<ProdutoView>>() {
                }).getBody();
        return produtos == null ? List.of() : produtos;
    }
}
