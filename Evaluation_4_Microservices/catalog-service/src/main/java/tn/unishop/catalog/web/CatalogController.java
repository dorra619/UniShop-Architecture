package tn.unishop.catalog.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.unishop.catalog.dto.ProduitDTO;
import tn.unishop.catalog.dto.ReservationRequestDTO;
import tn.unishop.catalog.dto.ReservationResponseDTO;
import tn.unishop.catalog.service.CatalogService;

import java.util.List;

/** Interface publique du microservice Catalogue. */
@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogService service;

    public CatalogController(CatalogService service) { this.service = service; }

    @GetMapping("/produits")
    public List<ProduitDTO> lister() { return service.lister(); }

    @GetMapping("/produits/recherche")
    public List<ProduitDTO> rechercher(@RequestParam(name = "q", defaultValue = "") String q) {
        return service.rechercher(q);
    }

    @GetMapping("/produits/{id}")
    public ProduitDTO detail(@PathVariable int id) { return service.detail(id); }

    @PostMapping("/produits/{id}/reservations")
    public ResponseEntity<ReservationResponseDTO> reserver(@PathVariable int id,
                                                           @Valid @RequestBody ReservationRequestDTO req) {
        return ResponseEntity.ok(service.reserver(id, req));
    }
}
