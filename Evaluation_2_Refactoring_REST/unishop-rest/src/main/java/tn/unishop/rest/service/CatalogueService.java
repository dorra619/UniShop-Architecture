package tn.unishop.rest.service;

import org.springframework.stereotype.Service;
import tn.unishop.rest.domain.Produit;
import tn.unishop.rest.dto.ProduitDTO;
import tn.unishop.rest.exception.RessourceIntrouvableException;
import tn.unishop.rest.mapper.ProduitMapper;
import tn.unishop.rest.repository.ProduitRepository;

import java.util.List;

/** Règles d'affichage du catalogue : le contrôleur ne connaît ni la SQL ni le domaine. */
@Service
public class CatalogueService {
    private final ProduitRepository repository;
    private final ProduitMapper mapper;

    public CatalogueService(ProduitRepository repository, ProduitMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<ProduitDTO> lister() {
        return mapper.toDTO(repository.findAll());
    }

    public List<ProduitDTO> rechercher(String terme) {
        if (terme == null) terme = "";
        return mapper.toDTO(repository.rechercher(terme));
    }

    public ProduitDTO trouverParId(int id) {
        Produit p = repository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Produit introuvable : id=" + id));
        return mapper.toDTO(p);
    }
}
