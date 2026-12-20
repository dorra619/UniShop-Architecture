package tn.unishop.notification;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.unishop.notification.dto.NotificationRequestDTO;
import tn.unishop.notification.dto.NotificationResponseDTO;
import tn.unishop.notification.service.NotificationService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test reel du domaine Notification sur sa base H2 dediee. */
@SpringBootTest
class NotificationServiceTest {

    @Autowired private NotificationService service;

    @Test
    void notificationEstPersisteeEtConsultable() {
        NotificationResponseDTO r = service.enregistrer(new NotificationRequestDTO(
                "ORD-NOTIF-1", "CONFIRMEE", "Client Test", "Commande confirmee", new BigDecimal("49.90")));

        assertEquals("CONFIRMEE", r.statut());
        assertEquals(new BigDecimal("49.90"), r.montantTotal());
        assertEquals("CONFIRMEE", service.consulter("ORD-NOTIF-1").statut());
    }

    @Test
    void enregistrementEstIdempotent() {
        NotificationRequestDTO req = new NotificationRequestDTO(
                "ORD-NOTIF-2", "REFUSEE", "Client Test", "Stock insuffisant", new BigDecimal("1899.00"));
        NotificationResponseDTO first = service.enregistrer(req);
        NotificationResponseDTO second = service.enregistrer(req);

        assertEquals(first.id(), second.id());
        assertTrue(service.compter() >= 2);
    }
}
