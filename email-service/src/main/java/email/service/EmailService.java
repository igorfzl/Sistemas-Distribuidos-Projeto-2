package email.service;

import common.event.EmailEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final int LIMITE_HISTORICO = 200;

    private final List<EmailEnviado> enviados = new CopyOnWriteArrayList<>();
    private final Set<String> processados = ConcurrentHashMap.newKeySet();

    public void enviar(EmailEvent evento) {
        if (!processados.add(evento.eventId())) {
            log.warn("E-mail {} ja processado. Ignorando duplicidade.", evento.eventId());
            return;
        }

        log.info("""
                ===== E-MAIL ENVIADO (simulacao) =====
                Para...: {}
                Assunto: {}
                Tipo...: {}
                Compra.: {}
                Corpo..:
                {}
                =======================================""",
                evento.destinatario(), evento.assunto(), evento.tipo(), evento.compraId(), evento.corpoMensagem());

        enviados.add(new EmailEnviado(
                evento.eventId(),
                evento.compraId(),
                evento.destinatario(),
                evento.assunto(),
                evento.tipo(),
                evento.corpoMensagem(),
                evento.criadoEm()));

        if (enviados.size() > LIMITE_HISTORICO) {
            enviados.remove(0);
        }
    }

    public List<EmailEnviado> listar() {
        return List.copyOf(enviados);
    }

    public List<EmailEnviado> listarPorCompra(String compraId) {
        return enviados.stream().filter(e -> e.compraId().equals(compraId)).toList();
    }

    public record EmailEnviado(
            String eventId,
            String compraId,
            String destinatario,
            String assunto,
            String tipo,
            String corpoMensagem,
            java.time.Instant criadoEm
    ) {
    }
}
