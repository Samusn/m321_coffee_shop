package ch.bbw.ss.cartservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.bbw.ss.cartservice.config.CartProperties;
import ch.bbw.ss.cartservice.domain.Cart;
import ch.bbw.ss.cartservice.domain.CartItem;
import ch.bbw.ss.cartservice.repository.CartRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    private static final String CUSTOMER_ID = "customer-1";
    private static final Duration TTL = Duration.ofDays(7);

    @Mock
    private CartRepository cartRepository;

    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(cartRepository, new CartProperties(TTL));
    }

    @Test
    void shouldReturnEmptyCartWhenNoCartExists() {
        // Given
        when(cartRepository.findById(CUSTOMER_ID)).thenReturn(Optional.empty());

        // When
        Cart cart = cartService.getCart(CUSTOMER_ID);

        // Then
        assertThat(cart.getCustomerId()).isEqualTo(CUSTOMER_ID);
        assertThat(cart.getItems()).isEmpty();
        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldReturnStoredCartWhenCartExists() {
        // Given
        Cart storedCart = new Cart(CUSTOMER_ID);
        storedCart.getItems().add(new CartItem(1L, 2, new BigDecimal("3.50")));
        when(cartRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(storedCart));

        // When
        Cart cart = cartService.getCart(CUSTOMER_ID);

        // Then
        assertThat(cart.getItems())
                .extracting(CartItem::getProductId, CartItem::getQuantity)
                .containsExactly(tuple(1L, 2));
    }

    @Test
    void shouldSumQuantityWhenSameProductIsAddedToStoredCart() {
        // Given
        Cart storedCart = new Cart(CUSTOMER_ID);
        storedCart.getItems().add(new CartItem(1L, 2, new BigDecimal("3.50")));
        when(cartRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(storedCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Cart cart = cartService.addItem(CUSTOMER_ID, 1L, 3, new BigDecimal("4.00"));

        // Then
        assertThat(cart.getItems())
                .extracting(CartItem::getProductId, CartItem::getQuantity)
                .containsExactly(tuple(1L, 5));
        assertThat(cart.getItems().getFirst().getUnitPrice()).isEqualByComparingTo("3.50");
    }

    @Test
    void shouldAcceptItemWhenPriceIsZero() {
        // Given
        when(cartRepository.findById(CUSTOMER_ID)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Cart cart = cartService.addItem(CUSTOMER_ID, 1L, 1, BigDecimal.ZERO);

        // Then
        assertThat(cart.getItems())
                .extracting(CartItem::getProductId, CartItem::getQuantity)
                .containsExactly(tuple(1L, 1));
        assertThat(cart.total()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldKeepOtherItemsWhenItemIsRemoved() {
        // Given
        Cart storedCart = new Cart(CUSTOMER_ID);
        storedCart.getItems().add(new CartItem(1L, 2, new BigDecimal("3.50")));
        storedCart.getItems().add(new CartItem(2L, 1, new BigDecimal("4.20")));
        when(cartRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(storedCart));
        ArgumentCaptor<Cart> savedCart = ArgumentCaptor.forClass(Cart.class);

        // When
        cartService.removeItem(CUSTOMER_ID, 1L);

        // Then
        verify(cartRepository).save(savedCart.capture());
        assertThat(savedCart.getValue().getItems())
                .extracting(CartItem::getProductId)
                .containsExactly(2L);
    }

    @Test
    void shouldDeleteCartWhenLastItemIsRemoved() {
        // Given
        Cart storedCart = new Cart(CUSTOMER_ID);
        storedCart.getItems().add(new CartItem(1L, 2, new BigDecimal("3.50")));
        when(cartRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(storedCart));

        // When
        cartService.removeItem(CUSTOMER_ID, 1L);

        // Then
        assertThat(storedCart.getItems()).isEmpty();
        verify(cartRepository).deleteById(CUSTOMER_ID);
        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldNotFailWhenRemovingFromMissingCart() {
        // Given
        when(cartRepository.findById(CUSTOMER_ID)).thenReturn(Optional.empty());

        // When / Then
        assertThatCode(() -> cartService.removeItem(CUSTOMER_ID, 99L)).doesNotThrowAnyException();
        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldSetTtlFromPropertiesWhenSavingCart() {
        // Given
        when(cartRepository.findById(CUSTOMER_ID)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ArgumentCaptor<Cart> savedCart = ArgumentCaptor.forClass(Cart.class);

        // When
        cartService.addItem(CUSTOMER_ID, 1L, 2, new BigDecimal("3.50"));

        // Then
        verify(cartRepository).save(savedCart.capture());
        assertThat(savedCart.getValue().getTimeToLive()).isEqualTo(TTL.toSeconds());
        assertThat(savedCart.getValue().getItems())
                .extracting(CartItem::getProductId, CartItem::getQuantity)
                .containsExactly(tuple(1L, 2));
    }

    @Test
    void shouldThrowWhenQuantityIsZero() {
        // Given
        BigDecimal unitPrice = new BigDecimal("3.50");

        // When / Then
        assertThatThrownBy(() -> cartService.addItem(CUSTOMER_ID, 1L, 0, unitPrice))
                .isInstanceOf(InvalidCartItemException.class);
        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenQuantityIsNegative() {
        // Given
        BigDecimal unitPrice = new BigDecimal("3.50");

        // When / Then
        assertThatThrownBy(() -> cartService.addItem(CUSTOMER_ID, 1L, -1, unitPrice))
                .isInstanceOf(InvalidCartItemException.class);
        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenPriceIsNegative() {
        // Given
        BigDecimal unitPrice = new BigDecimal("-0.01");

        // When / Then
        assertThatThrownBy(() -> cartService.addItem(CUSTOMER_ID, 1L, 2, unitPrice))
                .isInstanceOf(InvalidCartItemException.class);
        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenPriceIsNull() {
        // Given
        BigDecimal unitPrice = null;

        // When / Then
        assertThatThrownBy(() -> cartService.addItem(CUSTOMER_ID, 1L, 2, unitPrice))
                .isInstanceOf(InvalidCartItemException.class);
        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenProductIdIsNull() {
        // Given
        BigDecimal unitPrice = new BigDecimal("3.50");

        // When / Then
        assertThatThrownBy(() -> cartService.addItem(CUSTOMER_ID, null, 2, unitPrice))
                .isInstanceOf(InvalidCartItemException.class);
        verify(cartRepository, never()).save(any());
    }
}
