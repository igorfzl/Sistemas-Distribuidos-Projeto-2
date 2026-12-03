package common.event;

import java.time.Instant;
import java.util.List;

public record CompraCriadaEvent(
        String eventId,
        String compraId,
        String email,
        Double valorTotal,
        List<ItemCompra> itens,
        Endereco endereco,
        String numeroCartao,
        Instant criadoEm
) {
}
