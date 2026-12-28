package ch.bbw.ss.productservice.repository;

import ch.bbw.ss.productservice.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * JPA repository for products.
 *
 * <p>Acceptance criterion 4: own PostgreSQL database is connected.
 * Tests: {@code ProductIntegrationTest#shouldPersistProductWhenCreatedViaRest},
 * {@code ProductIntegrationTest#shouldReturnStoredProductWhenGetByIdIsCalled}.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
