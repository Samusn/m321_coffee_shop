package ch.bbw.ss.orderservice.domain;

/**
 * Thrown when an order status change is not allowed. Translated to 409 Conflict.
 */
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
