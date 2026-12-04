package loja.client;

import loja.dto.CepView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class CepClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public CepClient(RestTemplate restTemplate, @Value("${app.cep-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public CepView buscar(String cep) {
        try {
            return restTemplate.getForObject(baseUrl + "/cep/" + cep, CepView.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }
}
