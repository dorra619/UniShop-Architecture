package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/** Branche métier du processus : refuse la commande sans appeler le service d'écriture. */
@Component("refuserCommandeDelegate")
public class RefuserCommandeDelegate implements JavaDelegate {
    @Override
    public void execute(DelegateExecution execution) {
        int stock = ((Number) execution.getVariable("stock")).intValue();
        int quantite = ((Number) execution.getVariable("quantite")).intValue();
        execution.setVariable("statut", "REFUSEE");
        execution.setVariable("commandeId", null);
        execution.setVariable("montantTotal", "0");
        execution.setVariable("motif", "Stock insuffisant : " + stock + " disponible(s) pour "
                + quantite + " demandé(s).");
        execution.setVariable("notification", "Commande refusée : stock insuffisant.");
    }
}
