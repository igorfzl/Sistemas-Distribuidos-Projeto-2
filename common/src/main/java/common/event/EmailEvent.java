package common.event;

import java.time.Instant;

public record EmailEvent(
        String eventId,
        String compraId,
        String destinatario,
        String assunto,
        String corpoMensagem,
        String tipo,
        Instant criadoEm
) {
}
