package ch.bbw.ss.productservice.web.dto;

import ch.bbw.ss.productservice.domain.Product;
import java.math.BigDecimal;

/**
 * Product in the REST response.
 *
 * @param id          ID of the product
 * @param name        name of the product
 * @param description description of the product
 * @param price       price of the product
 * @param stock       stock of the product
 */
public record ProductResponse(Long id, String name, String description, BigDecimal price, int stock) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock());
    }
}
