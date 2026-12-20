package tn.unishop.rest.exception;

/** Ressource absente -> HTTP 404. */
public class RessourceIntrouvableException extends RuntimeException {
    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
