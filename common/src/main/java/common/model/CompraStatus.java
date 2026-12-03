package common.model;

public enum CompraStatus {
    AGUARDANDO_PAGAMENTO("Aguardando pagamento"),
    PAGAMENTO_FALHOU("Pagamento recusado"),
    CONCLUIDA("Compra concluida");

    private final String descricao;

    CompraStatus(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
