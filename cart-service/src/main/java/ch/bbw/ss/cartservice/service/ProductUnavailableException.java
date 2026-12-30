package ch.bbw.ss.cartservice.service;

/** Thrown when the price cannot be loaded because the product service is unavailable. */
public class ProductUnavailableException extends RuntimeException {

    public ProductUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
