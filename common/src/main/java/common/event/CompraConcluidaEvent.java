package common.event;

import java.time.Instant;
import java.util.List;

public record CompraConcluidaEvent(
        String eventId,
        String compraId,
        String email,
        Double valorTotal,
        String numeroNota,
        String chaveAcesso,
        List<ItemCompra> itens,
        Endereco endereco,
        Instant concluidaEm
) {
}
