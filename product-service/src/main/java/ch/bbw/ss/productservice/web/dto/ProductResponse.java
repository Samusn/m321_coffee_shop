package ch.bbw.ss.productservice.web.dto;

import ch.bbw.ss.productservice.domain.Product;
import java.math.BigDecimal;

/**
 * Product in the REST response.
 *
 * <p>Acceptance criterion 2: business logic reachable via REST.
 * Tests: {@code ProductControllerTest#shouldReturnProductWhenGetByIdIsCalled},
 * {@code ProductControllerTest#shouldReturnProductsWhenGetAllIsCalled}.
 *
 * @param id          ID of the product
 * @param name        name of the product
 * @param description description of the product
 * @param price       price of the product
 * @param stock       stock of the product
 */
public record ProductResponse(Long id, String name, String description, BigDecimal price, int stock) {

    public static ProductResponse from(Product product) {
        // TODO: Build a ProductResponse from id, name, description, price and stock of the given product.
        throw new UnsupportedOperationException("TODO");
    }
}
