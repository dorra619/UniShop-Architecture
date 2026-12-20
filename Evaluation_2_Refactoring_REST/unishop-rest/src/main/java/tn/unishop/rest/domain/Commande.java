package tn.unishop.rest.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Modèle métier Commande avec ses lignes. */
public record Commande(int id, int clientId, LocalDateTime dateCommande, String statut,
                       BigDecimal montantTotal, List<LigneCommande> lignes) {
}
