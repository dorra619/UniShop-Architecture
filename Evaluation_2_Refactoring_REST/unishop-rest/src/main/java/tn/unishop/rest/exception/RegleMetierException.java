package tn.unishop.rest.exception;

/** Violation d'une règle métier (stock insuffisant, stock modifié...) -> HTTP 409. */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
