package tn.unishop.soa.delegate;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;

/** Vérifie l'appel POST vers le service Commande et la remontée des variables métier. */
class PasserCommandeDelegateTest {
    @Test
    void consommeLeServiceCommandeEtEnregistreLaReponse() {
        RestTemplate rest = new RestTemplate();
        MockRestServiceServer serveur = MockRestServiceServer.bindTo(rest).build();
        serveur.expect(requestTo("http://localhost:8086/api/commandes"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"produitId\":1,\"nom\":\"Client SOA\","
                        + "\"email\":\"soa@example.com\",\"quantite\":2}"))
                .andRespond(withStatus(org.springframework.http.HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"id\":9,\"montantTotal\":3798.00,\"statut\":\"EN_ATTENTE\"}"));

        DelegateExecution execution = mock(DelegateExecution.class);
        when(execution.getVariable("produitId")).thenReturn(1);
        when(execution.getVariable("nom")).thenReturn("Client SOA");
        when(execution.getVariable("email")).thenReturn("soa@example.com");
        when(execution.getVariable("quantite")).thenReturn(2);

        new PasserCommandeDelegate(rest, "http://localhost:8086/api").execute(execution);

        verify(execution).setVariable("commandeId", 9);
        verify(execution).setVariable("statut", "ACCEPTEE");
        verify(execution).setVariable("serviceCommandeAppele", true);
        serveur.verify();
    }
}
