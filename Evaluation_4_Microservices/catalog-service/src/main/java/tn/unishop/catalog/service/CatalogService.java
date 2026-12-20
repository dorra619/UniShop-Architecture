package tn.unishop.catalog.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unishop.catalog.dto.ProduitDTO;
import tn.unishop.catalog.dto.ReservationRequestDTO;
import tn.unishop.catalog.dto.ReservationResponseDTO;
import tn.unishop.catalog.exception.RessourceIntrouvableException;
import tn.unishop.catalog.exception.RegleMetierException;
import tn.unishop.catalog.repository.ProduitRepository;

import java.util.List;

/** Domaine Catalogue : lecture du catalogue et reservation atomique du stock. */
@Service
public class CatalogService {
    private static final Logger LOG = LoggerFactory.getLogger(CatalogService.class);
    private final ProduitRepository repository;

    public CatalogService(ProduitRepository repository) { this.repository = repository; }

    public List<ProduitDTO> lister() { return repository.lister(); }

    public List<ProduitDTO> rechercher(String q) { return repository.rechercher(q); }

    public ProduitDTO detail(int id) {
        return repository.trouver(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Produit introuvable : id=" + id));
    }

    /** Reservation idempotente par reference de commande (protege contre les retries reseau). */
    @Transactional
    public ReservationResponseDTO reserver(int id, ReservationRequestDTO req) {
        var deja = repository.findReservation(req.commandeRef());
        if (deja.isPresent()) return deja.get();

        ProduitDTO produit = detail(id);
        if (produit.stock() < req.quantite()) {
            throw new RegleMetierException("Stock insuffisant : " + produit.stock()
                    + " disponible(s) pour " + req.quantite() + " demande(s).");
        }
        if (!repository.reserverStock(id, req.quantite())) {
            throw new RegleMetierException("Le stock a change. Veuillez reessayer.");
        }
        int restant = repository.stockRestant(id);
        repository.insererReservation(req.commandeRef(), id, req.quantite(), restant);
        LOG.info("[CATALOG] reservation enregistree : ref={}, produit={}, quantite={}, stockRestant={}",
                req.commandeRef(), id, req.quantite(), restant);
        return new ReservationResponseDTO(id, req.quantite(), restant, req.commandeRef(), false);
    }
}
