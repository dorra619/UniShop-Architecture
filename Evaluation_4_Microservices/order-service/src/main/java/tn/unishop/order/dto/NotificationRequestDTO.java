package tn.unishop.order.dto;

/** Evenement envoye au microservice Notification apres la decision sur la commande. */
public record NotificationRequestDTO(
        String commandeRef,
        String statut,
        String clientNom,
        String message,
        java.math.BigDecimal montantTotal
) {}
