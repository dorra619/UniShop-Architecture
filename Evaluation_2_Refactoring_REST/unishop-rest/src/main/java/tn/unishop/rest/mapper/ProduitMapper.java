package tn.unishop.rest.mapper;

import org.springframework.stereotype.Component;
import tn.unishop.rest.domain.Produit;
import tn.unishop.rest.dto.ProduitDTO;

import java.util.List;

/** Conversion explicite domaine -> DTO : aucune annotation sur le modèle métier. */
@Component
public class ProduitMapper {
    public ProduitDTO toDTO(Produit p) {
        return new ProduitDTO(p.id(), p.nom(), p.description(), p.prix(), p.categorie(), p.stock());
    }

    public List<ProduitDTO> toDTO(List<Produit> produits) {
        return produits.stream().map(this::toDTO).toList();
    }
}
