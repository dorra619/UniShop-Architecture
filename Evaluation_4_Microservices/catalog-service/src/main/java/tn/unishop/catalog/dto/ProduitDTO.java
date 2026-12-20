package tn.unishop.catalog.dto;

import java.math.BigDecimal;

/** Contrat public du catalogue : aucun objet JPA/interne n'est expose. */
public record ProduitDTO(
        int id,
        String nom,
        String description,
        BigDecimal prix,
        String categorie,
        int stock
) {}
