package tn.unishop.gateway.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import tn.unishop.gateway.dto.HealthDTO;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Passerelle HTTP : chaque requete recue est transmise physiquement au microservice
 * proprietaire via RestTemplate. Aucune logique metier n'est executee ici.
 */
@RestController
public class GatewayController {
    private static final Logger LOG = LoggerFactory.getLogger(GatewayController.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final RestTemplate rest;
    private final RouteResolver resolver;
    private final int port;
    private final String catalogUrl;
    private final String orderUrl;
    private final String notificationUrl;

    public GatewayController(RestTemplate rest,
                             RouteResolver resolver,
                             @Value("${server.port}") int port,
                             @Value("${services.catalog.url}") String catalogUrl,
                             @Value("${services.order.url}") String orderUrl,
                             @Value("${services.notification.url}") String notificationUrl) {
        this.rest = rest;
        this.resolver = resolver;
        this.port = port;
        this.catalogUrl = catalogUrl;
        this.orderUrl = orderUrl;
        this.notificationUrl = notificationUrl;
    }

    @GetMapping("/health")
    public HealthDTO health() {
        return new HealthDTO("api-gateway", "UP", port, "/api/produits, /api/commandes, /api/notifications");
    }

    @GetMapping("/api/health")
    public HealthDTO healthAliased() { return health(); }

    /** Verification reelle : la passerelle appelle effectivement les trois /health. */
    @GetMapping("/api/sante")
    public Map<String, Object> sante() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("gateway", health());
        r.put("catalog-service", verifier("catalog-service", catalogUrl + "/health"));
        r.put("order-service", verifier("order-service", orderUrl + "/health"));
        r.put("notification-service", verifier("notification-service", notificationUrl + "/health"));
        return r;
    }

    @RequestMapping("/api/**")
    public ResponseEntity<byte[]> proxy(HttpServletRequest request) {
        String path = request.getRequestURI();
        String query = request.getQueryString();
        String cible = resolver.resoudre(path);

        if (cible == null) {
            LOG.warn("[GW] route inconnue : {}", path);
            return erreur(HttpStatus.NOT_FOUND, "Aucun microservice ne gere la route " + path);
        }

        String url = cible + path + (query == null || query.isBlank() ? "" : "?" + query);
        LOG.info("[GW] {}{} -> {}", request.getMethod(), path, url);

        byte[] corps;
        try {
            corps = request.getInputStream().readAllBytes();
        } catch (IOException e) {
            return erreur(HttpStatus.BAD_REQUEST, "Corps de requete illisible : " + e.getMessage());
        }

        HttpHeaders entete = new HttpHeaders();
        String contentType = request.getContentType();
        if (contentType != null && !contentType.isBlank()) {
            entete.setContentType(MediaType.parseMediaType(contentType));
        }

        try {
            ResponseEntity<byte[]> reponse = rest.exchange(
                    url,
                    HttpMethod.valueOf(request.getMethod()),
                    new HttpEntity<>(corps, entete),
                    byte[].class);
            return repondre(reponse.getStatusCode(), reponse.getHeaders().getContentType(),
                    reponse.getHeaders().getLocation() == null ? null : reponse.getHeaders().getLocation().toString(),
                    reponse.getBody());
        } catch (HttpStatusCodeException e) {
            MediaType mt = e.getResponseHeaders() == null ? null : e.getResponseHeaders().getContentType();
            String location = e.getResponseHeaders() == null || e.getResponseHeaders().getLocation() == null
                    ? null : e.getResponseHeaders().getLocation().toString();
            LOG.warn("[GW] {} renvoie {} pour {}", cible, e.getStatusCode(), url);
            return repondre(e.getStatusCode(), mt, location, e.getResponseBodyAsByteArray());
        } catch (ResourceAccessException e) {
            LOG.error("[GW] microservice indisponible : {} ({})", cible, e.getMessage());
            return erreur(HttpStatus.SERVICE_UNAVAILABLE,
                    "Microservice indisponible (" + cible + ") : " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> verifier(String service, String url) {
        try {
            Map<String, Object> m = rest.getForObject(url, Map.class);
            if (m == null) m = new LinkedHashMap<>();
            m.put("accessible", true);
            LOG.info("[GW] verification {}: OK", url);
            return m;
        } catch (RestClientException e) {
            LOG.warn("[GW] verification {}: KO ({})", url, e.getMessage());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("service", service);
            m.put("status", "DOWN");
            m.put("accessible", false);
            m.put("erreur", e.getMessage());
            return m;
        }
    }

    private ResponseEntity<byte[]> repondre(HttpStatusCode statut, MediaType type, String location, byte[] corps) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(type == null ? MediaType.APPLICATION_JSON : type);
        if (location != null) h.add("Location", location);
        return new ResponseEntity<>(corps == null ? new byte[0] : corps, h, statut);
    }

    private ResponseEntity<byte[]> erreur(HttpStatus statut, String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("code", statut.name());
        m.put("message", message);
        m.put("service", "api-gateway");
        try {
            return ResponseEntity.status(statut)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(MAPPER.writeValueAsBytes(m));
        } catch (Exception e) {
            return ResponseEntity.status(statut)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(message.getBytes(StandardCharsets.UTF_8));
        }
    }
}
