package common.config;

public final class RabbitNames {

    private RabbitNames() {
    }

    public static final String EXCHANGE = "ecommerce.exchange";
    public static final String DLX = "ecommerce.dlx";

    public static final String FILA_PAGAMENTO = "fila.pagamento";
    public static final String FILA_PAGAMENTO_DLQ = "fila.pagamento.dlq";
    public static final String FILA_FISCAL = "fila.fiscal";
    public static final String FILA_ESTOQUE = "fila.estoque";
    public static final String FILA_ENTREGA = "fila.entrega";
    public static final String FILA_EMAIL = "fila.email";
    public static final String FILA_COMPRA_CONCLUIDA = "fila.compra.concluida";

    public static final String RK_PAGAMENTO = "pagamento";
    public static final String RK_PAGAMENTO_DLQ = "pagamento.dlq";
    public static final String RK_FISCAL = "fiscal";
    public static final String RK_ESTOQUE = "estoque";
    public static final String RK_ENTREGA = "entrega";
    public static final String RK_EMAIL = "email";
    public static final String RK_COMPRA_CONCLUIDA = "compra.concluida";
}
