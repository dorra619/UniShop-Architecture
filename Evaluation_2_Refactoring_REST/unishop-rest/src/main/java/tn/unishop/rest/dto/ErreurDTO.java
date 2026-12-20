package tn.unishop.rest.dto;

import java.time.Instant;
import java.util.Map;

/** Format de réponse d'erreur uniforme pour toute l'API. */
public record ErreurDTO(String code, String message, Instant horodatage,
                        Map<String, String> violations) {
}
