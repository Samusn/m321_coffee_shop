package ch.bbw.ss.orderservice.service;

/**
 * Thrown when an order is placed for an empty cart. Translated to 400 Bad Request.
 */
public class EmptyCartException extends RuntimeException {

    public EmptyCartException(String message) {
        super(message);
    }
}
