package ch.bbw.ss.productservice.repository;

import ch.bbw.ss.productservice.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * JPA repository for products.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
