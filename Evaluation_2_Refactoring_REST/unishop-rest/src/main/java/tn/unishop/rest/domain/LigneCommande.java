package tn.unishop.rest.domain;

import java.math.BigDecimal;

/** Ligne d'une commande : produit, quantité et prix unitaire figé au moment de la commande. */
public record LigneCommande(int commandeId, int produitId, int quantite, BigDecimal prixUnitaire) {
}
