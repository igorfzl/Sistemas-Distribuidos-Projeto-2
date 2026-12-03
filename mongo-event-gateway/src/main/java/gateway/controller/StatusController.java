package gateway.controller;

import gateway.service.MongoEventGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StatusController {

    private final MongoEventGateway gateway;

    public StatusController(MongoEventGateway gateway) {
        this.gateway = gateway;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "servico", "mongo-event-gateway",
                "eventosPublicados", gateway.getEventosPublicados(),
                "ultimoEvento", gateway.getUltimoEvento() == null ? "" : gateway.getUltimoEvento().toString());
    }
}
