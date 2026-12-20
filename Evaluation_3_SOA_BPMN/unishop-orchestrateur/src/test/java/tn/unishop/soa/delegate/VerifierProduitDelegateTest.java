package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/** Vérifie que la tâche BPMN consomme bien GET /api/produits/{id} et alimente les variables. */
class VerifierProduitDelegateTest {
    @Test
    void consommeLeServiceCatalogueEtAlimenteLeProcessus() {
        RestTemplate rest = new RestTemplate();
        MockRestServiceServer serveur = MockRestServiceServer.bindTo(rest).build();
        serveur.expect(requestTo("http://localhost:8086/api/produits/1"))
                .andRespond(withSuccess(
                        "{\"id\":1,\"nom\":\"Ordinateur portable\",\"prix\":1899.00,\"stock\":10}",
                        MediaType.APPLICATION_JSON));

        DelegateExecution execution = mock(DelegateExecution.class);
        when(execution.getVariable("produitId")).thenReturn(1);

        new VerifierProduitDelegate(rest, "http://localhost:8086/api").execute(execution);

        verify(execution).setVariable("produitNom", "Ordinateur portable");
        verify(execution).setVariable("stock", 10);
        verify(execution).setVariable("serviceCatalogueAppele", true);
        serveur.verify();
    }
}
