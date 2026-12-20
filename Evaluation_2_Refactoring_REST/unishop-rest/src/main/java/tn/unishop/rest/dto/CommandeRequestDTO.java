package tn.unishop.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** DTO d'entrée pour passer une commande. Validation déclarative à la frontière de l'API. */
public record CommandeRequestDTO(
        @NotNull(message = "L'identifiant du produit est obligatoire.") Integer produitId,
        @NotBlank(message = "Le nom du client est obligatoire.") String nom,
        @NotBlank(message = "L'e-mail est obligatoire.")
        @Email(message = "L'adresse e-mail doit être valide.") String email,
        @NotNull(message = "La quantité est obligatoire.")
        @Min(value = 1, message = "La quantité doit être supérieure ou égale à 1.") Integer quantite) {
}
