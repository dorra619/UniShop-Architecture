package tn.unishop.gateway;

import org.junit.jupiter.api.Test;
import tn.unishop.gateway.web.RouteResolver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Test unitaire du routage de la passerelle (les appels HTTP reels sont testes en bout en bout). */
class RouteResolverTest {

    private final RouteResolver resolver =
            new RouteResolver("http://catalog", "http://order", "http://notification");

    @Test
    void catalogueEstRoutéVersCatalogService() {
        assertEquals("http://catalog", resolver.resoudre("/api/produits/1"));
        assertEquals("http://catalog", resolver.resoudre("/api/produits/recherche"));
    }

    @Test
    void commandesEtNotificationsSontRoutésVersLeursServices() {
        assertEquals("http://order", resolver.resoudre("/api/commandes"));
        assertEquals("http://notification", resolver.resoudre("/api/notifications/ORD-1"));
        assertNull(resolver.resoudre("/api/inconnu"));
    }
}
