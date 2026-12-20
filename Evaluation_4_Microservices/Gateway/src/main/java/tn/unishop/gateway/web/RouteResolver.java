package tn.unishop.gateway.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Registre statique simple : associe un chemin public au microservice proprietaire. */
@Component
public class RouteResolver {
    private final String catalogUrl;
    private final String orderUrl;
    private final String notificationUrl;

    public RouteResolver(@Value("${services.catalog.url}") String catalogUrl,
                         @Value("${services.order.url}") String orderUrl,
                         @Value("${services.notification.url}") String notificationUrl) {
        this.catalogUrl = catalogUrl;
        this.orderUrl = orderUrl;
        this.notificationUrl = notificationUrl;
    }

    public String resoudre(String path) {
        if (path == null) return null;
        if (path.startsWith("/api/produits")) return catalogUrl;
        if (path.startsWith("/api/commandes")) return orderUrl;
        if (path.startsWith("/api/notifications")) return notificationUrl;
        return null;
    }
}
