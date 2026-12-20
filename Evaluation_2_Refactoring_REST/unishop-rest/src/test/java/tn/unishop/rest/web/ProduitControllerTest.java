package tn.unishop.rest.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.unishop.rest.dto.ProduitDTO;
import tn.unishop.rest.exception.GestionnaireErreurs;
import tn.unishop.rest.exception.RessourceIntrouvableException;
import tn.unishop.rest.service.CatalogueService;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests HTTP réels de la couche contrôleur (MockMvc standalone). */
class ProduitControllerTest {
    private CatalogueService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(CatalogueService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ProduitController(service))
                .setControllerAdvice(new GestionnaireErreurs())
                .build();
    }

    @Test
    void listeRetourneLesProduits() throws Exception {
        when(service.lister()).thenReturn(List.of(
                new ProduitDTO(1, "Souris sans fil", "desc", new BigDecimal("49.90"), "Accessoires", 40),
                new ProduitDTO(2, "Clavier USB", "desc", new BigDecimal("69.00"), "Accessoires", 25)));
        mvc.perform(get("/api/produits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nom").value("Souris sans fil"));
    }

    @Test
    void detailRetourneLeProduit() throws Exception {
        when(service.trouverParId(1)).thenReturn(
                new ProduitDTO(1, "Souris sans fil", "desc", new BigDecimal("49.90"), "Accessoires", 40));
        mvc.perform(get("/api/produits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.prix").value(49.90));
    }

    @Test
    void produitInexistantDonne404() throws Exception {
        when(service.trouverParId(99)).thenThrow(new RessourceIntrouvableException("Produit introuvable"));
        mvc.perform(get("/api/produits/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESSOURCE_INTROUVABLE"));
    }

    @Test
    void rechercheFiltreLesProduits() throws Exception {
        when(service.rechercher("souris")).thenReturn(List.of(
                new ProduitDTO(1, "Souris sans fil", "desc", new BigDecimal("49.90"), "Accessoires", 40)));
        mvc.perform(get("/api/produits/recherche").param("q", "souris"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
