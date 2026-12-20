package tn.unishop.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.unishop.catalog.dto.ReservationRequestDTO;
import tn.unishop.catalog.dto.ReservationResponseDTO;
import tn.unishop.catalog.service.CatalogService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Test reel du domaine Catalogue sur la base H2 dediee. */
@SpringBootTest
class CatalogServiceTest {

    @Autowired private CatalogService service;

    @Test
    void catalogueInitialContientQuatreProduits() {
        assertEquals(4, service.lister().size());
        assertEquals("Ordinateur portable", service.detail(1).nom());
    }

    @Test
    void rechercheProduitInsensibleALaCasse() {
        assertEquals(1, service.rechercher("souris").size());
        assertEquals("Souris sans fil", service.rechercher("souris").get(0).nom());

        assertEquals(1, service.rechercher("Souris").size());
        assertEquals("Souris sans fil", service.rechercher("Souris").get(0).nom());

        assertEquals(1, service.rechercher("SOURIS").size());
        assertEquals("Souris sans fil", service.rechercher("SOURIS").get(0).nom());
    }

    @Test
    void reservationDecrementeLeStockEtEstIdempotente() {
        ReservationResponseDTO r = service.reserver(2, new ReservationRequestDTO(2, "TEST-CAT-1"));
        assertEquals(38, r.stockRestant());
        assertEquals(false, r.dejaReserve());

        ReservationResponseDTO again = service.reserver(2, new ReservationRequestDTO(2, "TEST-CAT-1"));
        assertTrue(again.dejaReserve());
        assertEquals(38, again.stockRestant());
    }
}
