package tn.unishop.order;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import tn.unishop.order.client.CatalogClient;
import tn.unishop.order.client.NotificationClient;
import tn.unishop.order.dto.CatalogProduitDTO;
import tn.unishop.order.dto.CommandeRequestDTO;
import tn.unishop.order.dto.CommandeResponseDTO;
import tn.unishop.order.dto.NotificationRequestDTO;
import tn.unishop.order.dto.ReservationResponseDTO;
import tn.unishop.order.service.CommandeService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Test du domaine Commande avec clients HTTP simules uniquement dans les tests unitaires. */
@SpringBootTest
class CommandeServiceTest {

    @Autowired private CommandeService service;
    @MockBean private CatalogClient catalog;
    @MockBean private NotificationClient notification;

    private CommandeRequestDTO demande(int q) {
        return new CommandeRequestDTO(1, "Client Test", "client.test@example.com", q);
    }

    @Test
    void commandeConfirmeeReserveLeStockEtNotifie() {
        when(catalog.getProduit(1)).thenReturn(new CatalogProduitDTO(1, "Ordinateur portable", new BigDecimal("1899.00"), 10));
        when(catalog.reserver(anyInt(), anyString(), anyInt()))
                .thenReturn(new ReservationResponseDTO(1, 1, 9, "ORD-TEST-1", false));
        when(notification.notifier(any(NotificationRequestDTO.class))).thenReturn(true);

        CommandeResponseDTO r = service.passer(demande(1));

        assertEquals("CONFIRMEE", r.statut());
        assertEquals(new BigDecimal("1899.00"), r.montantTotal());
        assertTrue(r.notificationEnvoyee());
        verify(catalog).reserver(anyInt(), anyString(), anyInt());
        verify(notification).notifier(any(NotificationRequestDTO.class));
    }

    @Test
    void stockInsuffisantRefuseSansReserver() {
        when(catalog.getProduit(1)).thenReturn(new CatalogProduitDTO(1, "Ordinateur portable", new BigDecimal("1899.00"), 1));
        when(notification.notifier(any(NotificationRequestDTO.class))).thenReturn(true);

        CommandeResponseDTO r = service.passer(demande(5));

        assertEquals("REFUSEE", r.statut());
        assertTrue(r.motif().contains("Stock insuffisant"));
        verify(notification).notifier(any(NotificationRequestDTO.class));
    }
}
