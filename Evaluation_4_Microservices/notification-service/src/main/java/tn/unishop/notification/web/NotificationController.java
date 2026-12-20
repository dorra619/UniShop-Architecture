package tn.unishop.notification.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.unishop.notification.dto.NotificationRequestDTO;
import tn.unishop.notification.dto.NotificationResponseDTO;
import tn.unishop.notification.service.NotificationService;

import java.net.URI;
import java.util.List;

/** Interface publique du microservice Notification. */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;

    public NotificationController(NotificationService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<NotificationResponseDTO> recevoir(@Valid @RequestBody NotificationRequestDTO req) {
        NotificationResponseDTO r = service.enregistrer(req);
        return ResponseEntity.created(URI.create("/api/notifications/" + r.commandeRef())).body(r);
    }

    @GetMapping
    public List<NotificationResponseDTO> lister() { return service.lister(); }

    @GetMapping("/{reference}")
    public NotificationResponseDTO consulter(@PathVariable String reference) {
        return service.consulter(reference);
    }
}
