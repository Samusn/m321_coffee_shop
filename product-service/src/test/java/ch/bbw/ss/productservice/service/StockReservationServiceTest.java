package ch.bbw.ss.productservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.bbw.ss.productservice.domain.Product;
import ch.bbw.ss.productservice.event.OrderCreatedEvent;
import ch.bbw.ss.productservice.event.OrderItemEvent;
import ch.bbw.ss.productservice.messaging.StockEventPublisher;
import ch.bbw.ss.productservice.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Tests for issue #12, acceptance criteria 2 and 3: all-or-nothing stock reservation after
 * {@code order-created}, result on {@code stock-reserved} or {@code stock-rejected}.
 */
@ExtendWith(MockitoExtension.class)
class StockReservationServiceTest {

    private static final Long ORDER_ID = 42L;
    private static final String CUSTOMER_ID = "customer-1";

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockEventPublisher stockEventPublisher;

    private StockReservationService stockReservationService;

    @BeforeEach
    void setUp() {
        stockReservationService = new StockReservationService(productRepository, stockEventPublisher);
    }

    @Test
    void shouldReduceStockAndPublishReservedWhenAllItemsAvailable() {
        // Given
        Product espresso = product(1L, 10);
        Product latte = product(2L, 5);
        when(productRepository.findAllById(any())).thenReturn(List.of(espresso, latte));
        OrderCreatedEvent event = new OrderCreatedEvent(ORDER_ID, CUSTOMER_ID, List.of(
                new OrderItemEvent(1L, 3),
                new OrderItemEvent(2L, 5)));

        // When
        stockReservationService.reserve(event);

        // Then
        assertThat(espresso.getStock()).isEqualTo(7);
        assertThat(latte.getStock()).isZero();
        verify(stockEventPublisher).publishReserved(ORDER_ID, CUSTOMER_ID);
        verify(stockEventPublisher, never()).publishRejected(any(), any());
    }

    @Test
    void shouldPublishRejectedWithoutReducingStockWhenOneItemIsInsufficient() {
        // Given
        Product espresso = product(1L, 10);
        Product latte = product(2L, 1);
        when(productRepository.findAllById(any())).thenReturn(List.of(espresso, latte));
        OrderCreatedEvent event = new OrderCreatedEvent(ORDER_ID, CUSTOMER_ID, List.of(
                new OrderItemEvent(1L, 3),
                new OrderItemEvent(2L, 2)));

        // When
        stockReservationService.reserve(event);

        // Then
        assertThat(espresso.getStock()).isEqualTo(10);
        assertThat(latte.getStock()).isEqualTo(1);
        verify(stockEventPublisher).publishRejected(eq(ORDER_ID), anyString());
        verify(stockEventPublisher, never()).publishReserved(any(), any());
    }

    @Test
    void shouldPublishRejectedWhenProductDoesNotExist() {
        // Given
        Product espresso = product(1L, 10);
        when(productRepository.findAllById(any())).thenReturn(List.of(espresso));
        OrderCreatedEvent event = new OrderCreatedEvent(ORDER_ID, CUSTOMER_ID, List.of(
                new OrderItemEvent(1L, 3),
                new OrderItemEvent(99L, 1)));

        // When
        stockReservationService.reserve(event);

        // Then
        assertThat(espresso.getStock()).isEqualTo(10);
        verify(stockEventPublisher).publishRejected(eq(ORDER_ID), anyString());
        verify(stockEventPublisher, never()).publishReserved(any(), any());
    }

    @Test
    void shouldPublishRejectedWhenQuantityIsZeroOrNegative() {
        // Given
        Product espresso = product(1L, 10);
        Product latte = product(2L, 5);
        lenient().when(productRepository.findAllById(any())).thenReturn(List.of(espresso, latte));
        OrderCreatedEvent event = new OrderCreatedEvent(ORDER_ID, CUSTOMER_ID, List.of(
                new OrderItemEvent(1L, 0),
                new OrderItemEvent(2L, -1)));

        // When
        stockReservationService.reserve(event);

        // Then
        assertThat(espresso.getStock()).isEqualTo(10);
        assertThat(latte.getStock()).isEqualTo(5);
        verify(stockEventPublisher).publishRejected(eq(ORDER_ID), anyString());
        verify(stockEventPublisher, never()).publishReserved(any(), any());
    }

    @Test
    void shouldPublishRejectedWhenItemListIsEmpty() {
        // Given
        lenient().when(productRepository.findAllById(any())).thenReturn(List.of());
        OrderCreatedEvent event = new OrderCreatedEvent(ORDER_ID, CUSTOMER_ID, List.of());

        // When
        stockReservationService.reserve(event);

        // Then
        verify(stockEventPublisher).publishRejected(eq(ORDER_ID), anyString());
        verify(stockEventPublisher, never()).publishReserved(any(), any());
    }

    private static Product product(Long id, int stock) {
        Product product = new Product("Product " + id, "Description", new BigDecimal("3.50"), stock);
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }
}
