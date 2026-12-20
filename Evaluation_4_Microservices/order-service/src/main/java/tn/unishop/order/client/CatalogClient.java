package tn.unishop.order.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import tn.unishop.order.dto.CatalogProduitDTO;
import tn.unishop.order.dto.ReservationResponseDTO;
import tn.unishop.order.exception.RessourceIntrouvableException;

import java.util.Map;

/** Client HTTP reel vers le microservice Catalogue (aucun appel simule). */
@Component
public class CatalogClient {
    private static final Logger LOG = LoggerFactory.getLogger(CatalogClient.class);
    private final RestTemplate rest;
    private final String baseUrl;

    public CatalogClient(RestTemplate rest, @Value("${services.catalog.url}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
    }

    public CatalogProduitDTO getProduit(int id) {
        String url = baseUrl + "/api/produits/" + id;
        LOG.info("[ORDER->CATALOG] GET {}", url);
        try {
            CatalogProduitDTO p = rest.getForObject(url, CatalogProduitDTO.class);
            if (p == null) throw new RessourceIntrouvableException("Produit introuvable : id=" + id);
            return p;
        } catch (HttpClientErrorException.NotFound e) {
            throw new RessourceIntrouvableException("Produit introuvable : id=" + id);
        }
    }

    public ReservationResponseDTO reserver(int id, String reference, int quantite) {
        String url = baseUrl + "/api/produits/" + id + "/reservations";
        LOG.info("[ORDER->CATALOG] POST {} ref={} quantite={}", url, reference, quantite);
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> corps = Map.of("commandeRef", reference, "quantite", quantite);
        return rest.postForObject(url, new HttpEntity<>(corps, h), ReservationResponseDTO.class);
    }
}
