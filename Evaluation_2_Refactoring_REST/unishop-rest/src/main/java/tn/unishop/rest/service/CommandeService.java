package tn.unishop.rest.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unishop.rest.domain.Commande;
import tn.unishop.rest.domain.LigneCommande;
import tn.unishop.rest.dto.CommandeRequestDTO;
import tn.unishop.rest.dto.CommandeResponseDTO;
import tn.unishop.rest.dto.LigneCommandeDTO;
import tn.unishop.rest.exception.RegleMetierException;
import tn.unishop.rest.exception.RessourceIntrouvableException;
import tn.unishop.rest.repository.CommandeRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Règle métier centralisée : une seule responsabilité, une seule transaction.
 * Les règles sont strictement celles de l'application UniShop d'origine :
 * quantité > 0, stock suffisant, verrouillage FOR UPDATE, insertion client/commande/ligne,
 * décrémentation atomique du stock, rollback en cas d'erreur.
 */
@Service
public class CommandeService {
    private final CommandeRepository commandes;

    public CommandeService(CommandeRepository commandes) {
        this.commandes = commandes;
    }

    @Transactional
    public CommandeResponseDTO passerCommande(CommandeRequestDTO req) {
        int quantite = req.quantite();
        if (quantite < 1) {
            throw new RegleMetierException("La quantité doit être supérieure à zéro.");
        }

        CommandeRepository.PrixEtStock produit = commandes.findPrixEtStockForUpdate(req.produitId())
                .orElseThrow(() -> new RessourceIntrouvableException("Produit introuvable."));
        if (produit.stock() < quantite) {
            throw new RegleMetierException("Stock insuffisant pour la quantité demandée.");
        }

        int clientId = commandes.insererClient(req.nom().trim(), req.email().trim());
        BigDecimal total = produit.prix().multiply(BigDecimal.valueOf(quantite));
        int commandeId = commandes.insererCommande(clientId, total);
        commandes.insererLigne(commandeId, req.produitId(), quantite, produit.prix());

        if (commandes.decrementerStock(req.produitId(), quantite) != 1) {
            throw new RegleMetierException("Le stock a changé. Veuillez réessayer.");
        }

        Commande c = commandes.findById(commandeId)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable après création."));
        List<LigneCommandeDTO> lignes = c.lignes().stream()
                .map(this::versDTO).toList();
        return new CommandeResponseDTO(c.id(), req.nom().trim(), c.montantTotal(),
                c.statut(), c.dateCommande(), lignes);
    }

    @Transactional(readOnly = true)
    public CommandeResponseDTO consulter(int id) {
        Commande c = commandes.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Commande introuvable : id=" + id));
        List<LigneCommandeDTO> lignes = c.lignes().stream().map(this::versDTO).toList();
        String nomClient = commandes.findNomClient(id).orElse(null);
        return new CommandeResponseDTO(c.id(), nomClient, c.montantTotal(), c.statut(), c.dateCommande(), lignes);
    }

    private LigneCommandeDTO versDTO(LigneCommande l) {
        return new LigneCommandeDTO(l.produitId(), l.quantite(), l.prixUnitaire());
    }
}
