package estoque.model;

public class ProdutoEstoque {

    private String id;
    private String nome;
    private Integer quantidadeEmEstoque;

    public ProdutoEstoque() {
    }

    public ProdutoEstoque(String id, String nome, Integer quantidadeEmEstoque) {
        this.id = id;
        this.nome = nome;
        this.quantidadeEmEstoque = quantidadeEmEstoque;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getQuantidadeEmEstoque() {
        return quantidadeEmEstoque;
    }

    public void setQuantidadeEmEstoque(Integer quantidadeEmEstoque) {
        this.quantidadeEmEstoque = quantidadeEmEstoque;
    }
}
