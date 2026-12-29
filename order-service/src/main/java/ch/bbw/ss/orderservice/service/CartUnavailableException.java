package ch.bbw.ss.orderservice.service;

/**
 * Thrown when the cart service fails or responds too slowly. Translated to 503 Service Unavailable.
 */
public class CartUnavailableException extends RuntimeException {

    public CartUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
