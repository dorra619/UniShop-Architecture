package tn.unishop.order.dto;

import java.math.BigDecimal;

/** Contrat de sortie du microservice Commande. */
public record CommandeResponseDTO(
        int id,
        String reference,
        String statut,
        BigDecimal montantTotal,
        String clientNom,
        String produitNom,
        int quantite,
        String motif,
        boolean notificationEnvoyee
) {}
