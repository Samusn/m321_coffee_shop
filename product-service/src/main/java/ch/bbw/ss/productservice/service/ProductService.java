package ch.bbw.ss.productservice.service;

import ch.bbw.ss.productservice.domain.Product;
import ch.bbw.ss.productservice.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Business logic of the product catalog: list, load, create and update.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product create(String name, String description, BigDecimal price, int stock) {
        return productRepository.save(new Product(name, description, price, stock));
    }

    public Product update(Long id, String name, String description, BigDecimal price, int stock) {
        Product product = findById(id);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        return productRepository.save(product);
    }
}
