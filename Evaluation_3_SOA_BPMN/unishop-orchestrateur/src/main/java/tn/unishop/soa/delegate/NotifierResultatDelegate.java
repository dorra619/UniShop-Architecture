package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

/** Dernière tâche du processus : trace la décision prise par l'orchestrateur. */
@Component("notifierResultatDelegate")
public class NotifierResultatDelegate implements JavaDelegate {
    private static final Logger LOG = Logger.getLogger("UniShop-Orchestrateur");

    @Override
    public void execute(DelegateExecution execution) {
        String message = String.valueOf(execution.getVariable("notification"));
        execution.setVariable("notificationFinale", message);
        LOG.info("[BPMN " + execution.getProcessInstanceId() + "] " + message);
    }
}
