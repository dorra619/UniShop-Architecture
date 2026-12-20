package tn.unishop.notification.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.unishop.notification.dto.HealthDTO;

@RestController
public class HealthController {
    private final int port;
    public HealthController(@Value("${server.port}") int port) { this.port = port; }

    @GetMapping({"/health", "/api/health"})
    public HealthDTO health() {
        return new HealthDTO("notification-service", "UP", port, "H2:notificationdb (dediee)");
    }
}
