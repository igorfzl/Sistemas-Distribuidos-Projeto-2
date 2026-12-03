package common.event;

import java.time.Instant;
import java.util.List;

public record PagamentoAprovadoEvent(
        String eventId,
        String compraId,
        String email,
        Double valorTotal,
        String codigoTransacao,
        List<ItemCompra> itens,
        Endereco endereco,
        Instant aprovadoEm
) {
}
