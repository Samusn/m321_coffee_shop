package ch.bbw.ss.productservice.service;

import ch.bbw.ss.productservice.domain.Product;
import ch.bbw.ss.productservice.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Business logic of the product catalog: list, load, create and update.
 *
 * <p>Acceptance criterion 2: business logic reachable via REST.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Returns all products.
     *
     * <p>Acceptance criterion 2.
     * Tests: {@code ProductServiceTest#shouldReturnAllProductsWhenFindAllIsCalled}.
     */
    public List<Product> findAll() {
        // TODO: Return all products stored in productRepository.
        return Collections.emptyList();
    }

    /**
     * Returns the product with the given ID.
     *
     * <p>Acceptance criterion 2.
     * Tests: {@code ProductServiceTest#shouldReturnProductWhenIdExists},
     * {@code ProductServiceTest#shouldThrowWhenProductIdIsUnknown}.
     */
    public Product findById(Long id) {
        // TODO: Load the product with the given id from productRepository and return it.
        // TODO: Throw a ProductNotFoundException when productRepository has no product with the given id.
        return null;
    }

    /**
     * Stores a new product.
     *
     * <p>Acceptance criterion 2.
     * Tests: {@code ProductServiceTest#shouldSaveProductWhenCreateIsCalled}.
     */
    public Product create(String name, String description, BigDecimal price, int stock) {
        // TODO: Create a new Product from name, description, price and stock, save it in productRepository and return the saved product.
        return null;
    }

    /**
     * Overwrites the fields of an existing product and stores it.
     *
     * <p>Acceptance criterion 2.
     * Tests: {@code ProductServiceTest#shouldOverwriteFieldsWhenProductIsUpdated},
     * {@code ProductServiceTest#shouldThrowWhenUpdatingUnknownProduct}.
     */
    public Product update(Long id, String name, String description, BigDecimal price, int stock) {
        // TODO: Load the product via findById, overwrite name, description, price and stock, save it in productRepository and return the saved product.
        // TODO: Let the ProductNotFoundException from findById propagate when the id is unknown.
        return null;
    }
}
