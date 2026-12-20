package tn.unishop.order.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import tn.unishop.order.client.CatalogClient;
import tn.unishop.order.client.NotificationClient;
import tn.unishop.order.dto.CatalogProduitDTO;
import tn.unishop.order.dto.CommandeRequestDTO;
import tn.unishop.order.dto.CommandeResponseDTO;
import tn.unishop.order.dto.NotificationRequestDTO;
import tn.unishop.order.dto.ReservationResponseDTO;
import tn.unishop.order.exception.RegleMetierException;
import tn.unishop.order.exception.RessourceIntrouvableException;
import tn.unishop.order.repository.CommandeRepository;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Domaine Commande. Orchestre un saga synchrone :
 * 1) consulte Catalogue (GET), 2) reserve le stock (POST), 3) notifie le resultat (POST).
 * La base de commandes reste autonome : aucune jointure avec la base Catalogue.
 */
@Service
public class CommandeService {
    private final CommandeRepository repository;
    private final CatalogClient catalog;
    private final NotificationClient notification;

    public CommandeService(CommandeRepository repository, CatalogClient catalog, NotificationClient notification) {
        this.repository = repository;
        this.catalog = catalog;
        this.notification = notification;
    }

    @Transactional
    public CommandeResponseDTO passer(CommandeRequestDTO req) {
        if (req.quantite() < 1) {
            throw new RegleMetierException("La quantite doit etre superieure a zero.");
        }

        CatalogProduitDTO produit = catalog.getProduit(req.produitId());
        String reference = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String nom = req.nom().trim();
        String email = req.email().trim();
        BigDecimal total = produit.prix().multiply(BigDecimal.valueOf(req.quantite()));

        if (produit.stock() < req.quantite()) {
            String motif = "Stock insuffisant : " + produit.stock() + " disponible(s) pour "
                    + req.quantite() + " demande(s).";
            int id = repository.inserer(reference, nom, email, produit.id(), produit.nom(),
                    req.quantite(), total, "REFUSEE", motif);
            boolean envoye = notifier(reference, "REFUSEE", nom, total, motif);
            repository.marquerNotification(id, envoye);
            return repository.trouver(id).orElseThrow();
        }

        int id = repository.inserer(reference, nom, email, produit.id(), produit.nom(),
                req.quantite(), total, "EN_COURS", "");

        try {
            ReservationResponseDTO reservation = catalog.reserver(produit.id(), reference, req.quantite());
            if (reservation == null || reservation.produitId() != produit.id()) {
                throw new RegleMetierException("Reservation invalide renvoyee par catalog-service.");
            }
        } catch (RestClientException | RegleMetierException e) {
            String motif = "Echec de reservation du stock : " + e.getMessage();
            repository.mettreAJour(id, "ECHEC_RESERVATION", motif, false);
            boolean envoye = notifier(reference, "ECHEC_RESERVATION", nom, total, motif);
            repository.marquerNotification(id, envoye);
            return repository.trouver(id).orElseThrow();
        }

        repository.mettreAJour(id, "CONFIRMEE", "", false);
        boolean envoye = notifier(reference, "CONFIRMEE", nom, total,
                "Commande " + reference + " confirmee pour " + nom + ".");
        repository.marquerNotification(id, envoye);
        return repository.trouver(id).orElseThrow();
    }

    public CommandeResponseDTO consulter(int id) {
        return repository.trouver(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable : id=" + id));
    }

    public int compterCommandes() { return repository.compter(); }

    private boolean notifier(String reference, String statut, String nom, BigDecimal total, String message) {
        return notification.notifier(new NotificationRequestDTO(reference, statut, nom, message, total));
    }
}
