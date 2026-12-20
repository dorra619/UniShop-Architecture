package tn.unishop.order.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.unishop.order.dto.CommandeRequestDTO;
import tn.unishop.order.dto.CommandeResponseDTO;
import tn.unishop.order.service.CommandeService;

import java.net.URI;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {
    private final CommandeService service;

    public CommandeController(CommandeService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<CommandeResponseDTO> passer(@Valid @RequestBody CommandeRequestDTO req) {
        CommandeResponseDTO r = service.passer(req);
        if ("REFUSEE".equals(r.statut()) || "ECHEC_RESERVATION".equals(r.statut())) {
            return ResponseEntity.status(409).body(r);
        }
        return ResponseEntity.created(URI.create("/api/commandes/" + r.id())).body(r);
    }

    @GetMapping("/{id}")
    public CommandeResponseDTO consulter(@PathVariable int id) { return service.consulter(id); }
}
