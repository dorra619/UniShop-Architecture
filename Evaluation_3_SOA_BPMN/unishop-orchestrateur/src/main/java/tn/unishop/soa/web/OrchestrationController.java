package tn.unishop.soa.web;

import jakarta.validation.Valid;
import org.camunda.bpm.engine.HistoryService;
import org.camunda.bpm.engine.RepositoryService;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.history.HistoricActivityInstance;
import org.camunda.bpm.engine.history.HistoricProcessInstance;
import org.camunda.bpm.engine.history.HistoricVariableInstance;
import org.camunda.bpm.engine.repository.ProcessDefinition;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.unishop.soa.dto.DemandeCommandeDTO;
import tn.unishop.soa.dto.ResultatProcessusDTO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Façade de l'orchestrateur : démarre le processus BPMN et restitue son historique.
 * Les appels aux services UniShop sont faits par les delegates, pas par ce contrôleur.
 */
@RestController
@RequestMapping("/process")
public class OrchestrationController {
    public static final String DEFINITION_KEY = "unishop_commande";

    private final RuntimeService runtimeService;
    private final RepositoryService repositoryService;
    private final HistoryService historyService;

    public OrchestrationController(RuntimeService runtimeService,
                                   RepositoryService repositoryService,
                                   HistoryService historyService) {
        this.runtimeService = runtimeService;
        this.repositoryService = repositoryService;
        this.historyService = historyService;
    }

    @PostMapping("/commandes")
    @ResponseStatus(HttpStatus.CREATED)
    public ResultatProcessusDTO lancer(@Valid @RequestBody DemandeCommandeDTO demande) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("produitId", demande.produitId());
        variables.put("nom", demande.nom().trim());
        variables.put("email", demande.email().trim());
        variables.put("quantite", demande.quantite());

        ProcessInstance instance = runtimeService.startProcessInstanceByKey(DEFINITION_KEY, variables);
        attendreFin(instance.getId());

        Map<String, Object> vals = new HashMap<>();
        for (HistoricVariableInstance v : historyService.createHistoricVariableInstanceQuery()
                .processInstanceId(instance.getId()).list()) {
            vals.put(v.getName(), v.getValue());
        }

        List<String> activites = new ArrayList<>();
        for (HistoricActivityInstance a : historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(instance.getId()).orderByHistoricActivityInstanceStartTime().asc().list()) {
            activites.add(a.getActivityId() + " (" + a.getActivityName() + ")");
        }

        Object commandeId = vals.get("commandeId");
        return new ResultatProcessusDTO(
                instance.getId(),
                DEFINITION_KEY,
                String.valueOf(vals.getOrDefault("statut", "INCONNU")),
                commandeId == null ? null : ((Number) commandeId).intValue(),
                String.valueOf(vals.getOrDefault("montantTotal", "0")),
                String.valueOf(vals.getOrDefault("motif", "")),
                String.valueOf(vals.getOrDefault("notificationFinale", vals.getOrDefault("notification", ""))),
                activites);
    }

    @GetMapping("/definition")
    public Map<String, Object> definition() {
        ProcessDefinition def = repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey(DEFINITION_KEY).latestVersion().singleResult();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", def.getId());
        m.put("key", def.getKey());
        m.put("name", def.getName());
        m.put("version", def.getVersion());
        m.put("suspended", def.isSuspended());
        return m;
    }

    @GetMapping("/instances")
    public List<Map<String, Object>> instances() {
        List<Map<String, Object>> resultat = new ArrayList<>();
        for (HistoricProcessInstance p : historyService.createHistoricProcessInstanceQuery()
                .processDefinitionKey(DEFINITION_KEY).orderByProcessInstanceStartTime().desc().list()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("instanceId", p.getId());
            m.put("statut", p.getState() == null ? "TERMINE" : p.getState());
            m.put("dureeMs", p.getDurationInMillis());
            resultat.add(m);
        }
        return resultat;
    }

    private void attendreFin(String instanceId) {
        for (int i = 0; i < 50; i++) {
            HistoricProcessInstance p = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceId(instanceId).singleResult();
            if (p != null && p.getEndTime() != null) {
                return;
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
