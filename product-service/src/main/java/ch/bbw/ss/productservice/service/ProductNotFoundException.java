package ch.bbw.ss.productservice.service;

/**
 * Thrown when no product exists for the requested ID.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Product not found: " + id);
    }
}
