package ch.bbw.ss.cartservice.service;

/** Thrown when a product to be added to the cart does not exist. */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
