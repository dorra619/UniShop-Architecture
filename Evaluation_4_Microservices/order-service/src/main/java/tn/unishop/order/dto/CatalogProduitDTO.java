package tn.unishop.order.dto;

import java.math.BigDecimal;

/** Vue locale du produit consume depuis le microservice Catalogue. */
public record CatalogProduitDTO(int id, String nom, BigDecimal prix, int stock) {}
