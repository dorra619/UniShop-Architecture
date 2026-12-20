package tn.unishop.order.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import tn.unishop.order.dto.NotificationRequestDTO;

/** Client HTTP reel vers le microservice Notification. */
@Component
public class NotificationClient {
    private static final Logger LOG = LoggerFactory.getLogger(NotificationClient.class);
    private final RestTemplate rest;
    private final String baseUrl;

    public NotificationClient(RestTemplate rest, @Value("${services.notification.url}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
    }

    /** Retourne false sans faire echouer la commande si le service de notification est indisponible. */
    public boolean notifier(NotificationRequestDTO req) {
        String url = baseUrl + "/api/notifications";
        LOG.info("[ORDER->NOTIF] POST {} ref={} statut={}", url, req.commandeRef(), req.statut());
        try {
            HttpHeaders h = new HttpHeaders();
            h.setContentType(MediaType.APPLICATION_JSON);
            rest.postForEntity(url, new HttpEntity<>(req, h), Void.class);
            LOG.info("[ORDER->NOTIF] accuse recu pour {}", req.commandeRef());
            return true;
        } catch (RestClientException e) {
            LOG.warn("[ORDER->NOTIF] echec pour {} : {}", req.commandeRef(), e.getMessage());
            return false;
        }
    }
}
