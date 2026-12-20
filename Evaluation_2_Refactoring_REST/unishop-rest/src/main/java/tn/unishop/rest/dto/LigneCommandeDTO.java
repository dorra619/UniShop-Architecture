package tn.unishop.rest.dto;

import java.math.BigDecimal;

/** DTO d'une ligne de commande. */
public record LigneCommandeDTO(int produitId, int quantite, BigDecimal prixUnitaire) {
}
