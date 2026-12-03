package email.controller;

import email.service.EmailService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    @GetMapping("/emails")
    public List<EmailService.EmailEnviado> listar() {
        return emailService.listar();
    }

    @GetMapping("/emails/{compraId}")
    public List<EmailService.EmailEnviado> listarPorCompra(@PathVariable String compraId) {
        return emailService.listarPorCompra(compraId);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servico", "email-service");
    }
}
