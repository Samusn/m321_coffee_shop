package ch.bbw.ss.productservice.service;

/**
 * Thrown when no product exists for the requested ID.
 *
 * <p>Acceptance criterion 2: business logic reachable via REST (404 for unknown IDs).
 * Tests: {@code ProductServiceTest#shouldThrowWhenProductIdIsUnknown},
 * {@code ProductServiceTest#shouldThrowWhenUpdatingUnknownProduct}.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Product not found: " + id);
    }
}
