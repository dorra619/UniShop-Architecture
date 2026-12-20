package tn.unishop.rest.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.unishop.rest.dto.ProduitDTO;
import tn.unishop.rest.service.CatalogueService;

import java.util.List;

/** Contrôleur REST du catalogue : ne contient aucune règle métier ni SQL. */
@RestController
@RequestMapping("/api/produits")
@Tag(name = "Catalogue", description = "Consultation des produits UniShop")
public class ProduitController {
    private final CatalogueService service;

    public ProduitController(CatalogueService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister tous les produits")
    public List<ProduitDTO> lister() {
        return service.lister();
    }

    @GetMapping("/recherche")
    @Operation(summary = "Rechercher un produit par nom ou catégorie")
    public List<ProduitDTO> rechercher(@RequestParam(name = "q", defaultValue = "") String q) {
        return service.rechercher(q);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir le détail d'un produit")
    public ProduitDTO detail(@PathVariable int id) {
        return service.trouverParId(id);
    }
}
