package tn.unishop.notification.dto;

import java.math.BigDecimal;

/** Contrat de sortie : notification persistee dans la base dediee. */
public record NotificationResponseDTO(
        int id,
        String commandeRef,
        String statut,
        String clientNom,
        String message,
        BigDecimal montantTotal,
        String creeLe,
        String service
) {}
