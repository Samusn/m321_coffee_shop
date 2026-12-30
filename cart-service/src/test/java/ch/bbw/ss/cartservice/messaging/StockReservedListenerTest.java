package ch.bbw.ss.cartservice.messaging;

import static org.mockito.Mockito.verify;

import ch.bbw.ss.cartservice.client.ProductClient;
import ch.bbw.ss.cartservice.config.CartProperties;
import ch.bbw.ss.cartservice.event.StockReservedEvent;
import ch.bbw.ss.cartservice.repository.CartRepository;
import ch.bbw.ss.cartservice.service.CartService;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for issue #12, acceptance criterion 3: consumer for {@code stock-reserved} in the cart service.
 */
@ExtendWith(MockitoExtension.class)
class StockReservedListenerTest {

    private static final String CUSTOMER_ID = "customer-1";

    @Mock
    private CartRepository cartRepository;

    @Mock
    private ProductClient productClient;

    private StockReservedListener stockReservedListener;

    @BeforeEach
    void setUp() {
        CartService cartService = new CartService(
                cartRepository, new CartProperties(Duration.ofDays(7)), productClient);
        stockReservedListener = new StockReservedListener(cartService);
    }

    @Test
    void shouldDeleteCartOfCustomerWhenStockReservedEventIsConsumed() {
        // Given
        StockReservedEvent event = new StockReservedEvent(42L, CUSTOMER_ID);

        // When
        stockReservedListener.onStockReserved(event);

        // Then
        verify(cartRepository).deleteById(CUSTOMER_ID);
    }
}
