package tn.unishop.catalog.dto;

/** Accuse de reservation, consomme par le microservice Commande. */
public record ReservationResponseDTO(
        int produitId,
        int quantite,
        int stockRestant,
        String commandeRef,
        boolean dejaReserve
) {}
