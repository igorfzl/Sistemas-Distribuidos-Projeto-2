package common.event;

import java.time.Instant;
import java.util.List;

public record EntregaSolicitadaEvent(
        String eventId,
        String compraId,
        String email,
        Double valorTotal,
        String numeroNota,
        String chaveAcesso,
        List<ItemCompra> itens,
        Endereco endereco,
        String codigoRastreio,
        Instant solicitadaEm
) {
}
