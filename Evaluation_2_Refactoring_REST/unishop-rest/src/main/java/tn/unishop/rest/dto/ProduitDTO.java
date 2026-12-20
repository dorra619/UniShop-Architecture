package tn.unishop.rest.dto;

import java.math.BigDecimal;

/** DTO de sortie — l'entité métier n'est jamais exposée directement par l'API. */
public record ProduitDTO(int id, String nom, String description, BigDecimal prix,
                         String categorie, int stock) {
}
