package ch.bbw.ss.productservice.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Tests for issue #12: stock check and stock reduction used by the reservation.
 */
class ProductTest {

    @Test
    void shouldReturnTrueWhenStockEqualsQuantity() {
        // Given
        Product product = product(5);

        // When
        boolean available = product.hasStock(5);

        // Then
        assertThat(available).isTrue();
    }

    @Test
    void shouldReturnFalseWhenStockIsLowerThanQuantity() {
        // Given
        Product product = product(2);

        // When
        boolean available = product.hasStock(3);

        // Then
        assertThat(available).isFalse();
    }

    @Test
    void shouldReduceStockWhenEnoughStock() {
        // Given
        Product product = product(10);

        // When
        product.reduceStock(3);

        // Then
        assertThat(product.getStock()).isEqualTo(7);
    }

    @Test
    void shouldThrowWhenStockIsInsufficient() {
        // Given
        Product product = product(2);

        // When / Then
        assertThatThrownBy(() -> product.reduceStock(3))
                .isInstanceOf(IllegalStateException.class);
        assertThat(product.getStock()).isEqualTo(2);
    }

    private static Product product(int stock) {
        return new Product("Espresso", "Strong coffee", new BigDecimal("3.50"), stock);
    }
}
