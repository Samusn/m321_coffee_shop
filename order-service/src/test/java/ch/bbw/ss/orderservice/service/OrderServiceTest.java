package ch.bbw.ss.orderservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.bbw.ss.orderservice.client.CartClient;
import ch.bbw.ss.orderservice.client.dto.CartItemResponse;
import ch.bbw.ss.orderservice.client.dto.CartResponse;
import ch.bbw.ss.orderservice.domain.InvalidStatusTransitionException;
import ch.bbw.ss.orderservice.domain.Order;
import ch.bbw.ss.orderservice.domain.OrderItem;
import ch.bbw.ss.orderservice.domain.OrderStatus;
import ch.bbw.ss.orderservice.messaging.OrderEventPublisher;
import ch.bbw.ss.orderservice.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final String CUSTOMER_ID = "customer-1";
    private static final Long ORDER_ID = 1L;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartClient cartClient;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, cartClient, orderEventPublisher);
    }

    @Test
    void shouldPublishOrderCreatedWhenOrderIsSaved() {
        // Given
        CartResponse cart = new CartResponse(CUSTOMER_ID, List.of(
                new CartItemResponse(1L, 2, new BigDecimal("3.50"), new BigDecimal("7.00"))),
                new BigDecimal("7.00"));
        when(cartClient.getCart(CUSTOMER_ID)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", ORDER_ID);
            return saved;
        });
        ArgumentCaptor<Order> publishedOrder = ArgumentCaptor.forClass(Order.class);

        // When
        Order order = orderService.createOrder(CUSTOMER_ID);

        // Then
        verify(orderEventPublisher).publishOrderCreated(publishedOrder.capture());
        assertThat(publishedOrder.getValue()).isSameAs(order);
        assertThat(publishedOrder.getValue().getId()).isEqualTo(ORDER_ID);
        assertThat(publishedOrder.getValue().getCustomerId()).isEqualTo(CUSTOMER_ID);
        assertThat(publishedOrder.getValue().getItems())
                .extracting(OrderItem::getProductId, OrderItem::getQuantity)
                .containsExactly(tuple(1L, 2));
    }

    @Test
    void shouldNotPublishWhenCartIsEmpty() {
        // Given
        CartResponse emptyCart = new CartResponse(CUSTOMER_ID, List.of(), BigDecimal.ZERO);
        when(cartClient.getCart(CUSTOMER_ID)).thenReturn(emptyCart);

        // When / Then
        assertThatThrownBy(() -> orderService.createOrder(CUSTOMER_ID))
                .isInstanceOf(EmptyCartException.class);
        verify(orderEventPublisher, never()).publishOrderCreated(any());
    }

    @Test
    void shouldSetStatusBestaetigtWhenStockIsReserved() {
        // Given
        Order storedOrder = new Order(CUSTOMER_ID);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        orderService.confirmOrder(ORDER_ID);

        // Then
        assertThat(storedOrder.getStatus()).isEqualTo(OrderStatus.BESTAETIGT);
        verify(orderRepository).save(storedOrder);
    }

    @Test
    void shouldSetStatusAbgelehntWhenStockIsRejected() {
        // Given
        Order storedOrder = new Order(CUSTOMER_ID);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        orderService.rejectOrder(ORDER_ID);

        // Then
        assertThat(storedOrder.getStatus()).isEqualTo(OrderStatus.ABGELEHNT);
        verify(orderRepository).save(storedOrder);
    }

    @Test
    void shouldThrowWhenOrderToConfirmDoesNotExist() {
        // Given
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> orderService.confirmOrder(ORDER_ID))
                .isInstanceOf(OrderNotFoundException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldCreateOrderWithCartItemsWhenCartIsNotEmpty() {
        // Given
        CartResponse cart = new CartResponse(CUSTOMER_ID, List.of(
                new CartItemResponse(1L, 2, new BigDecimal("3.50"), new BigDecimal("7.00")),
                new CartItemResponse(2L, 1, new BigDecimal("4.20"), new BigDecimal("4.20"))),
                new BigDecimal("11.20"));
        when(cartClient.getCart(CUSTOMER_ID)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Order order = orderService.createOrder(CUSTOMER_ID);

        // Then
        assertThat(order.getCustomerId()).isEqualTo(CUSTOMER_ID);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.NEU);
        assertThat(order.getItems())
                .extracting(OrderItem::getProductId, OrderItem::getQuantity)
                .containsExactly(tuple(1L, 2), tuple(2L, 1));
        assertThat(order.getItems().getFirst().getUnitPrice()).isEqualByComparingTo("3.50");
        assertThat(order.total()).isEqualByComparingTo("11.20");
        verify(orderRepository).save(order);
    }

    @Test
    void shouldThrowEmptyCartExceptionWhenCartIsEmpty() {
        // Given
        CartResponse emptyCart = new CartResponse(CUSTOMER_ID, List.of(), BigDecimal.ZERO);
        when(cartClient.getCart(CUSTOMER_ID)).thenReturn(emptyCart);

        // When / Then
        assertThatThrownBy(() -> orderService.createOrder(CUSTOMER_ID))
                .isInstanceOf(EmptyCartException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowEmptyCartExceptionWhenCartItemsAreNull() {
        // Given
        CartResponse cartWithoutItems = new CartResponse(CUSTOMER_ID, null, BigDecimal.ZERO);
        when(cartClient.getCart(CUSTOMER_ID)).thenReturn(cartWithoutItems);

        // When / Then
        assertThatThrownBy(() -> orderService.createOrder(CUSTOMER_ID))
                .isInstanceOf(EmptyCartException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowEmptyCartExceptionWhenCartIsNull() {
        // Given
        when(cartClient.getCart(CUSTOMER_ID)).thenReturn(null);

        // When / Then
        assertThatThrownBy(() -> orderService.createOrder(CUSTOMER_ID))
                .isInstanceOf(EmptyCartException.class);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldReturnOrderWhenOrderExists() {
        // Given
        Order storedOrder = new Order(CUSTOMER_ID);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder));

        // When
        Order order = orderService.getOrder(ORDER_ID);

        // Then
        assertThat(order).isSameAs(storedOrder);
        assertThat(order.getCustomerId()).isEqualTo(CUSTOMER_ID);
    }

    @Test
    void shouldThrowOrderNotFoundExceptionWhenOrderDoesNotExist() {
        // Given
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> orderService.getOrder(ORDER_ID))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void shouldUpdateStatusWhenTransitionIsValid() {
        // Given
        Order storedOrder = new Order(CUSTOMER_ID);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Order order = orderService.updateStatus(ORDER_ID, OrderStatus.BESTAETIGT);

        // Then
        assertThat(order.getStatus()).isEqualTo(OrderStatus.BESTAETIGT);
        verify(orderRepository).save(storedOrder);
    }

    @Test
    void shouldThrowWhenStatusTransitionIsInvalid() {
        // Given
        Order storedOrder = new Order(CUSTOMER_ID);
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(storedOrder));

        // When / Then
        assertThatThrownBy(() -> orderService.updateStatus(ORDER_ID, OrderStatus.ABGESCHLOSSEN))
                .isInstanceOf(InvalidStatusTransitionException.class);
        assertThat(storedOrder.getStatus()).isEqualTo(OrderStatus.NEU);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowOrderNotFoundExceptionWhenStatusIsUpdatedForUnknownOrder() {
        // Given
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> orderService.updateStatus(ORDER_ID, OrderStatus.BESTAETIGT))
                .isInstanceOf(OrderNotFoundException.class);
        verify(orderRepository, never()).save(any());
    }
}
