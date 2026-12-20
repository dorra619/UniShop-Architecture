package tn.unishop.soa.dto;

import java.util.List;

/** Traçabilité renvoyée après exécution du processus BPMN. */
public record ResultatProcessusDTO(
        String instanceId,
        String definitionKey,
        String statut,
        Integer commandeId,
        String montantTotal,
        String motif,
        String notification,
        List<String> activites) {
}
