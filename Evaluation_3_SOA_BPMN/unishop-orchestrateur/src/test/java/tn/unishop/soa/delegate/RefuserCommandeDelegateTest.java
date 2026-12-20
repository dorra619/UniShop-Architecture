package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Vérifie la branche métier « stock insuffisant » sans appel au service d'écriture. */
class RefuserCommandeDelegateTest {
    @Test
    void refuseSansCreerDeCommande() {
        DelegateExecution execution = mock(DelegateExecution.class);
        when(execution.getVariable("stock")).thenReturn(2);
        when(execution.getVariable("quantite")).thenReturn(5);

        new RefuserCommandeDelegate().execute(execution);

        verify(execution).setVariable("statut", "REFUSEE");
        verify(execution).setVariable("commandeId", null);
        verify(execution).setVariable("motif",
                "Stock insuffisant : 2 disponible(s) pour 5 demandé(s).");
    }
}
