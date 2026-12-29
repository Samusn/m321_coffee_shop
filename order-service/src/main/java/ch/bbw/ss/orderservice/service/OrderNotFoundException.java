package ch.bbw.ss.orderservice.service;

/**
 * Thrown when no order exists for the given ID. Translated to 404 Not Found.
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String message) {
        super(message);
    }
}
