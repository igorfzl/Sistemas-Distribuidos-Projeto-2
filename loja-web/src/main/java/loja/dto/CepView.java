package loja.dto;

public record CepView(
        String cep,
        String logradouro,
        String bairro,
        String cidade,
        String estado
) {
}
