package ch.bbw.ss.productservice.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import ch.bbw.ss.productservice.domain.Product;
import ch.bbw.ss.productservice.event.OrderCreatedEvent;
import ch.bbw.ss.productservice.event.OrderItemEvent;
import ch.bbw.ss.productservice.repository.ProductRepository;
import ch.bbw.ss.productservice.service.StockReservationService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Tests for issue #12, acceptance criterion 3: consumer for {@code order-created} in the product service.
 */
@ExtendWith(MockitoExtension.class)
class OrderCreatedListenerTest {

    private static final Long ORDER_ID = 42L;
    private static final Long PRODUCT_ID = 1L;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockEventPublisher stockEventPublisher;

    private OrderCreatedListener orderCreatedListener;

    @BeforeEach
    void setUp() {
        StockReservationService stockReservationService =
                new StockReservationService(productRepository, stockEventPublisher);
        orderCreatedListener = new OrderCreatedListener(stockReservationService);
    }

    @Test
    void shouldReduceStockWhenOrderCreatedEventIsConsumed() {
        // Given
        Product espresso = new Product("Espresso", "Strong coffee", new BigDecimal("3.50"), 10);
        ReflectionTestUtils.setField(espresso, "id", PRODUCT_ID);
        when(productRepository.findAllById(any())).thenReturn(List.of(espresso));
        OrderCreatedEvent event = new OrderCreatedEvent(ORDER_ID, "customer-1",
                List.of(new OrderItemEvent(PRODUCT_ID, 4)));

        // When
        orderCreatedListener.onOrderCreated(event);

        // Then
        assertThat(espresso.getStock()).isEqualTo(6);
    }
}
