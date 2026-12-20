package tn.unishop.soa;

import org.camunda.bpm.engine.HistoryService;
import org.camunda.bpm.engine.RepositoryService;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.history.HistoricVariableInstance;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Test d'exécution réelle du fichier BPMN dans le moteur Camunda (services REST simulés). */
@SpringBootTest
class OrchestrationBpmnTest {
    @Autowired private RuntimeService runtimeService;
    @Autowired private RepositoryService repositoryService;
    @Autowired private HistoryService historyService;
    @MockBean private RestTemplate rest;

    private Map<String, Object> variables(int produitId, int quantite) {
        Map<String, Object> v = new HashMap<>();
        v.put("produitId", produitId);
        v.put("nom", "Client BPMN");
        v.put("email", "bpmn@example.com");
        v.put("quantite", quantite);
        return v;
    }

    private Map<String, Object> resultats(String instanceId) {
        Map<String, Object> out = new HashMap<>();
        for (HistoricVariableInstance v : historyService.createHistoricVariableInstanceQuery()
                .processInstanceId(instanceId).list()) {
            out.put(v.getName(), v.getValue());
        }
        return out;
    }

    private List<String> activites(String instanceId) {
        return historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(instanceId).orderByHistoricActivityInstanceStartTime().asc().list()
                .stream().map(a -> a.getActivityId()).toList();
    }

    @Test
    void definitionBpmnDployeeEtExcutable() {
        assertEquals(1, repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey("unishop_commande").count());
        assertNotNull(repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey("unishop_commande").latestVersion().singleResult());
    }

    @Test
    void brancheAcceptationAppelleLesDeuxServices() {
        when(rest.getForObject(anyString(), eq(Map.class))).thenReturn(Map.of(
                "id", 1, "nom", "Ordinateur portable", "prix", 1899.00, "stock", 10));
        when(rest.postForObject(anyString(), any(Map.class), eq(Map.class))).thenReturn(Map.of(
                "id", 9, "montantTotal", 3798.00, "statut", "EN_ATTENTE"));

        ProcessInstance pi = runtimeService.startProcessInstanceByKey(
                "unishop_commande", variables(1, 2));
        Map<String, Object> r = resultats(pi.getId());

        assertEquals("ACCEPTEE", r.get("statut"));
        assertEquals(9, r.get("commandeId"));
        assertEquals(Boolean.TRUE, r.get("serviceCatalogueAppele"));
        assertEquals(Boolean.TRUE, r.get("serviceCommandeAppele"));
        assertTrue(activites(pi.getId()).contains("passer_commande"));
        verify(rest).postForObject(anyString(), any(Map.class), eq(Map.class));
    }

    @Test
    void brancheRefusNappellePasLeServiceCommande() {
        when(rest.getForObject(anyString(), eq(Map.class))).thenReturn(Map.of(
                "id", 1, "nom", "Ordinateur portable", "prix", 1899.00, "stock", 1));

        ProcessInstance pi = runtimeService.startProcessInstanceByKey(
                "unishop_commande", variables(1, 5));
        Map<String, Object> r = resultats(pi.getId());

        assertEquals("REFUSEE", r.get("statut"));
        assertNotNull(r.get("motif"));
        assertTrue(String.valueOf(r.get("motif")).contains("Stock insuffisant"));
        assertTrue(activites(pi.getId()).contains("refuser_commande"));
        verify(rest, never()).postForObject(anyString(), any(Map.class), eq(Map.class));
    }
}
