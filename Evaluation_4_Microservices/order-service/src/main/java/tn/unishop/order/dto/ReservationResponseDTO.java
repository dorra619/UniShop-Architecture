package tn.unishop.order.dto;

/** Accuse de reservation recu du microservice Catalogue. */
public record ReservationResponseDTO(
        int produitId,
        int quantite,
        int stockRestant,
        String commandeRef,
        boolean dejaReserve
) {}
