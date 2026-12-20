package tn.unishop.rest.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.unishop.rest.dto.CommandeRequestDTO;
import tn.unishop.rest.dto.CommandeResponseDTO;
import tn.unishop.rest.service.CommandeService;

import java.net.URI;

/** Contrôleur REST des commandes : validation à l'entrée, délégation au service. */
@RestController
@RequestMapping("/api/commandes")
@Tag(name = "Commandes", description = "Passation et consultation des commandes UniShop")
public class CommandeController {
    private final CommandeService service;

    public CommandeController(CommandeService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Passer une commande (décrémente le stock)")
    public ResponseEntity<CommandeResponseDTO> passer(@Valid @RequestBody CommandeRequestDTO requete) {
        CommandeResponseDTO reponse = service.passerCommande(requete);
        return ResponseEntity.created(URI.create("/api/commandes/" + reponse.id())).body(reponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une commande")
    public CommandeResponseDTO consulter(@PathVariable int id) {
        return service.consulter(id);
    }
}
