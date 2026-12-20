package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Tâche de service BPMN : consomme GET /api/produits/{id} (service UniShop de l'éval 2)
 * et alimente les variables du processus utilisées par la passerelle de décision.
 */
@Component("verifierProduitDelegate")
public class VerifierProduitDelegate implements JavaDelegate {
    private final RestTemplate rest;
    private final String baseUrl;

    public VerifierProduitDelegate(RestTemplate rest,
                                   @Value("${unishop.api.base-url}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
    }

    @Override
    public void execute(DelegateExecution execution) {
        int produitId = ((Number) execution.getVariable("produitId")).intValue();
        @SuppressWarnings("unchecked")
        Map<String, Object> produit = rest.getForObject(baseUrl + "/produits/" + produitId, Map.class);

        if (produit == null || produit.get("id") == null) {
            throw new IllegalStateException("Réponse catalogue vide pour le produit " + produitId);
        }

        execution.setVariable("produitNom", String.valueOf(produit.get("nom")));
        execution.setVariable("prixUnitaire", String.valueOf(produit.get("prix")));
        execution.setVariable("stock", ((Number) produit.get("stock")).intValue());
        execution.setVariable("serviceCatalogueAppele", true);
    }
}
