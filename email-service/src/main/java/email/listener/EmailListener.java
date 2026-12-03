package email.listener;

import common.config.RabbitNames;
import common.event.EmailEvent;
import email.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EmailListener {

    private final EmailService emailService;

    public EmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitNames.FILA_EMAIL)
    public void consumir(EmailEvent evento) {
        emailService.enviar(evento);
    }
}
