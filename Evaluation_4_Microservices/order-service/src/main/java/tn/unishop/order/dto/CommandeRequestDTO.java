package tn.unishop.order.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/** Contrat d'entree du microservice Commande. */
public record CommandeRequestDTO(
        @Positive(message = "L'identifiant produit doit etre positif.") int produitId,
        @NotBlank(message = "Le nom est obligatoire.") String nom,
        @NotBlank(message = "L'email est obligatoire.") @Email(message = "L'email doit etre valide.") String email,
        @Positive(message = "La quantite doit etre superieure a zero.") int quantite
) {}
