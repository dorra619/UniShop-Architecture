package tn.unishop.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/** Contrat d'entree du microservice Notification (evenement recu d'order-service). */
public record NotificationRequestDTO(
        @NotBlank(message = "La reference de commande est obligatoire.") String commandeRef,
        @NotBlank(message = "Le statut est obligatoire.") String statut,
        String clientNom,
        String message,
        @NotNull(message = "Le montant est obligatoire.") BigDecimal montantTotal
) {}
