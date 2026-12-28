package ch.bbw.ss.cartservice.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CartTest {

    private static final String CUSTOMER_ID = "customer-1";

    @Test
    void shouldAddNewItemWhenProductNotInCart() {
        // Given
        Cart cart = new Cart(CUSTOMER_ID);

        // When
        cart.addItem(1L, 2, new BigDecimal("3.50"));

        // Then
        assertThat(cart.getItems()).hasSize(1);
        CartItem item = cart.getItems().getFirst();
        assertThat(item.getProductId()).isEqualTo(1L);
        assertThat(item.getQuantity()).isEqualTo(2);
        assertThat(item.getUnitPrice()).isEqualByComparingTo("3.50");
    }

    @Test
    void shouldSumQuantityWhenProductAlreadyInCart() {
        // Given
        Cart cart = new Cart(CUSTOMER_ID);
        cart.addItem(1L, 2, new BigDecimal("3.50"));

        // When
        cart.addItem(1L, 3, new BigDecimal("4.00"));

        // Then
        assertThat(cart.getItems()).hasSize(1);
        CartItem item = cart.getItems().getFirst();
        assertThat(item.getQuantity()).isEqualTo(5);
        assertThat(item.getUnitPrice()).isEqualByComparingTo("3.50");
    }

    @Test
    void shouldRemoveItemWhenProductInCart() {
        // Given
        Cart cart = new Cart(CUSTOMER_ID);
        cart.addItem(1L, 2, new BigDecimal("3.50"));
        cart.addItem(2L, 1, new BigDecimal("4.20"));

        // When
        cart.removeItem(1L);

        // Then
        assertThat(cart.getItems())
                .extracting(CartItem::getProductId)
                .containsExactly(2L);
    }

    @Test
    void shouldNotChangeCartWhenRemovingUnknownProduct() {
        // Given
        Cart cart = new Cart(CUSTOMER_ID);
        cart.addItem(1L, 2, new BigDecimal("3.50"));

        // When
        cart.removeItem(99L);

        // Then
        assertThat(cart.getItems()).hasSize(1);
        CartItem item = cart.getItems().getFirst();
        assertThat(item.getProductId()).isEqualTo(1L);
        assertThat(item.getQuantity()).isEqualTo(2);
    }

    @Test
    void shouldReturnZeroTotalWhenCartIsEmpty() {
        // Given
        Cart cart = Cart.empty(CUSTOMER_ID);

        // When
        BigDecimal total = cart.total();

        // Then
        assertThat(cart.getCustomerId()).isEqualTo(CUSTOMER_ID);
        assertThat(cart.getItems()).isEmpty();
        assertThat(total).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldCalculateTotalWhenCartHasItems() {
        // Given
        Cart cart = new Cart(CUSTOMER_ID);
        cart.addItem(1L, 2, new BigDecimal("3.50"));
        cart.addItem(2L, 1, new BigDecimal("4.20"));

        // When
        BigDecimal total = cart.total();

        // Then
        assertThat(total).isEqualByComparingTo("11.20");
    }
}
