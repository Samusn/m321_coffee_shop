package ch.bbw.ss.orderservice.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class OrderTest {

    private static final String CUSTOMER_ID = "customer-1";

    @Test
    void shouldHaveStatusNeuWhenCreated() {
        // Given
        String customerId = CUSTOMER_ID;

        // When
        Order order = new Order(customerId);

        // Then
        assertThat(order.getCustomerId()).isEqualTo(CUSTOMER_ID);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.NEU);
    }

    @Test
    void shouldSetCreatedAtWhenCreated() {
        // Given
        Instant before = Instant.now();

        // When
        Order order = new Order(CUSTOMER_ID);

        // Then
        assertThat(order.getCreatedAt()).isNotNull().isBetween(before, Instant.now());
    }

    @Test
    void shouldAppendItemWhenAddItemIsCalled() {
        // Given
        Order order = new Order(CUSTOMER_ID);

        // When
        order.addItem(1L, 2, new BigDecimal("3.50"));

        // Then
        assertThat(order.getItems()).hasSize(1);
        OrderItem item = order.getItems().getFirst();
        assertThat(item.getProductId()).isEqualTo(1L);
        assertThat(item.getQuantity()).isEqualTo(2);
        assertThat(item.getUnitPrice()).isEqualByComparingTo("3.50");
    }

    @Test
    void shouldChangeStatusWhenTransitionIsValid() {
        // Given
        Order order = new Order(CUSTOMER_ID);

        // When
        order.changeStatus(OrderStatus.BESTAETIGT);

        // Then
        assertThat(order.getStatus()).isEqualTo(OrderStatus.BESTAETIGT);
    }

    @Test
    void shouldThrowWhenTransitionIsInvalid() {
        // Given
        Order order = new Order(CUSTOMER_ID);

        // When / Then
        assertThatThrownBy(() -> order.changeStatus(OrderStatus.IN_ZUBEREITUNG))
                .isInstanceOf(InvalidStatusTransitionException.class);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.NEU);
    }

    @Test
    void shouldCalculateTotalWhenItemsArePresent() {
        // Given
        Order order = new Order(CUSTOMER_ID);
        order.getItems().add(new OrderItem(1L, 2, new BigDecimal("3.50")));
        order.getItems().add(new OrderItem(2L, 1, new BigDecimal("4.20")));

        // When
        BigDecimal total = order.total();

        // Then
        assertThat(total).isEqualByComparingTo("11.20");
    }

    @Test
    void shouldReturnZeroTotalWhenOrderHasNoItems() {
        // Given
        Order order = new Order(CUSTOMER_ID);

        // When
        BigDecimal total = order.total();

        // Then
        assertThat(total).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldCalculateLineTotalWhenQuantityIsGreaterThanOne() {
        // Given
        OrderItem item = new OrderItem(1L, 3, new BigDecimal("2.40"));

        // When
        BigDecimal lineTotal = item.lineTotal();

        // Then
        assertThat(lineTotal).isEqualByComparingTo("7.20");
    }
}
