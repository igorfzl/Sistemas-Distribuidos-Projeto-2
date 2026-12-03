package loja.dto;

public record ProdutoView(
        String id,
        String nome,
        String urlImagem,
        Double preco,
        Integer quantidadeEmEstoque
) {
}
