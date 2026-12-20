package tn.unishop.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/** Demande de reservation de stock, emise par le microservice Commande. */
public record ReservationRequestDTO(
        @Positive(message = "La quantite doit etre superieure a zero.") int quantite,
        @NotBlank(message = "La reference de commande est obligatoire.") String commandeRef
) {}
