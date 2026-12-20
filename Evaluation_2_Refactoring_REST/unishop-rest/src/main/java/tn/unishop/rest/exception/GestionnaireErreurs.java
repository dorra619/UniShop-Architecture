package tn.unishop.rest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.unishop.rest.dto.ErreurDTO;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/** Une seule politique d'erreurs pour toute l'API (codes HTTP + corps JSON cohérent). */
@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurDTO> introuvable(RessourceIntrouvableException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new ErreurDTO("RESSOURCE_INTROUVABLE", e.getMessage(), Instant.now(), Map.of()));
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurDTO> regleMetier(RegleMetierException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new ErreurDTO("REGLE_METIER", e.getMessage(), Instant.now(), Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDTO> validation(MethodArgumentNotValidException e) {
        Map<String, String> champs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(fe -> champs.put(fe.getField(), fe.getDefaultMessage()));
        return ResponseEntity.badRequest().body(new ErreurDTO(
                "VALIDATION_ECHEC", "La requête contient des données invalides.",
                Instant.now(), champs));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErreurDTO> argumentInvalide(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(
                new ErreurDTO("ARGUMENT_INVALIDE", e.getMessage(), Instant.now(), Map.of()));
    }
}
