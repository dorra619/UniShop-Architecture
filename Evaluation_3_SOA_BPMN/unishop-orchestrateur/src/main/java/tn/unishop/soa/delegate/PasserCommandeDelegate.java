package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/** Tâche de service BPMN : consomme POST /api/commandes et enregistre la réponse dans le processus. */
@Component("passerCommandeDelegate")
public class PasserCommandeDelegate implements JavaDelegate {
    private final RestTemplate rest;
    private final String baseUrl;

    public PasserCommandeDelegate(RestTemplate rest,
                                  @Value("${unishop.api.base-url}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
    }

    @Override
    public void execute(DelegateExecution execution) {
        Map<String, Object> corps = new HashMap<>();
        corps.put("produitId", execution.getVariable("produitId"));
        corps.put("nom", execution.getVariable("nom"));
        corps.put("email", execution.getVariable("email"));
        corps.put("quantite", execution.getVariable("quantite"));

        @SuppressWarnings("unchecked")
        Map<String, Object> reponse = rest.postForObject(baseUrl + "/commandes", corps, Map.class);
        if (reponse == null || reponse.get("id") == null) {
            throw new IllegalStateException("Le service Commande n'a pas renvoyé d'identifiant.");
        }

        execution.setVariable("commandeId", ((Number) reponse.get("id")).intValue());
        execution.setVariable("montantTotal", String.valueOf(reponse.get("montantTotal")));
        execution.setVariable("statut", "ACCEPTEE");
        execution.setVariable("motif", "");
        execution.setVariable("serviceCommandeAppele", true);
        execution.setVariable("notification", "Commande " + reponse.get("id")
                + " enregistrée pour " + execution.getVariable("nom") + ".");
    }
}
