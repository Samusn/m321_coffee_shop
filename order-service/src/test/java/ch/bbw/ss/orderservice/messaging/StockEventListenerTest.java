package ch.bbw.ss.orderservice.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import ch.bbw.ss.orderservice.client.CartClient;
import ch.bbw.ss.orderservice.domain.Order;
import ch.bbw.ss.orderservice.domain.OrderStatus;
import ch.bbw.ss.orderservice.event.StockRejectedEvent;
import ch.bbw.ss.orderservice.event.StockReservedEvent;
import ch.bbw.ss.orderservice.repository.OrderRepository;
import ch.bbw.ss.orderservice.service.OrderService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for issue #12, acceptance criterion 3: consumers for {@code stock-reserved} and
 * {@code stock-rejected} in the order service.
 */
@ExtendWith(MockitoExtension.class)
class StockEventListenerTest {

    private static final String CUSTOMER_ID = "customer-1";
    private static final Long ORDER_ID = 42L;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartClient cartClient;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    private StockEventListener stockEventListener;

    @BeforeEach
    void setUp() {
        OrderService orderService = new OrderService(orderRepository, cartClient, orderEventPublisher);
        stockEventListener = new StockEventListener(orderService);
    }

    @Test
    void shouldConfirmOrderWhenStockReservedEventIsConsumed() {
        // Given
        Order storedOrder = new Order(CUSTOMER_ID);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        stockEventListener.onStockReserved(new StockReservedEvent(ORDER_ID, CUSTOMER_ID));

        // Then
        assertThat(storedOrder.getStatus()).isEqualTo(OrderStatus.BESTAETIGT);
    }

    @Test
    void shouldRejectOrderWhenStockRejectedEventIsConsumed() {
        // Given
        Order storedOrder = new Order(CUSTOMER_ID);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        stockEventListener.onStockRejected(new StockRejectedEvent(ORDER_ID, "insufficient stock"));

        // Then
        assertThat(storedOrder.getStatus()).isEqualTo(OrderStatus.ABGELEHNT);
    }
}
