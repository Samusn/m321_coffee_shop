package ch.bbw.ss.productservice.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

/**
 * Request body to create or update a product.
 *
 * <p>Acceptance criterion 7: name not blank, price greater than zero, stock zero or more.
 * Tests: {@code ProductControllerTest#shouldReturnBadRequestWhenNameIsBlank},
 * {@code ProductControllerTest#shouldReturnBadRequestWhenPriceIsNotPositive},
 * {@code ProductControllerTest#shouldReturnBadRequestWhenStockIsNegative},
 * {@code ProductControllerTest#shouldReturnCreatedWhenStockIsZero}.
 *
 * @param name        name of the product, must not be blank
 * @param description optional description
 * @param price       price, must be greater than zero
 * @param stock       stock, must be zero or more
 */
public record ProductRequest(
        @NotBlank String name,
        String description,
        @NotNull @Positive BigDecimal price,
        @NotNull @PositiveOrZero Integer stock) {
}
