package tn.unishop.soa.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Entrée du processus métier : une demande de commande envoyée à l'orchestrateur. */
public record DemandeCommandeDTO(
        @NotNull(message = "produitId est obligatoire.") Integer produitId,
        @NotBlank(message = "Le nom du client est obligatoire.") String nom,
        @NotBlank(message = "L'e-mail est obligatoire.")
        @Email(message = "L'e-mail doit être valide.") String email,
        @NotNull(message = "La quantité est obligatoire.")
        @Min(value = 1, message = "La quantité doit être >= 1.") Integer quantite) {
}
