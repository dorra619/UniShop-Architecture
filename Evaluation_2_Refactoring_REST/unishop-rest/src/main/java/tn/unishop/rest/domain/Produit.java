package tn.unishop.rest.domain;

import java.math.BigDecimal;

/** Modèle métier Produit — mapping direct de la table Produit. */
public record Produit(int id, String nom, String description, BigDecimal prix, String categorie, int stock) {
}
