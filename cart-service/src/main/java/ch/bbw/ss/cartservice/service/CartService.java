package ch.bbw.ss.cartservice.service;

import ch.bbw.ss.cartservice.config.CartProperties;
import ch.bbw.ss.cartservice.domain.Cart;
import ch.bbw.ss.cartservice.repository.CartRepository;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

/**
 * Business logic of the cart: load, add, remove and clear.
 */
@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartProperties cartProperties;

    public CartService(CartRepository cartRepository, CartProperties cartProperties) {
        this.cartRepository = cartRepository;
        this.cartProperties = cartProperties;
    }

    public Cart getCart(String customerId) {
        return cartRepository.findById(customerId)
                .orElseGet(() -> Cart.empty(customerId));
    }

    public Cart addItem(String customerId, Long productId, int quantity, BigDecimal unitPrice) {
        validateItem(productId, quantity, unitPrice);
        Cart cart = getCart(customerId);
        cart.addItem(productId, quantity, unitPrice);
        cart.setTimeToLive(cartProperties.ttl().toSeconds());
        return cartRepository.save(cart);
    }

    private void validateItem(Long productId, int quantity, BigDecimal unitPrice) {
        if (productId == null) {
            throw new InvalidCartItemException("productId must not be null");
        }
        if (quantity <= 0) {
            throw new InvalidCartItemException("quantity must be greater than zero");
        }
        if (unitPrice == null) {
            throw new InvalidCartItemException("unitPrice must not be null");
        }
        if (unitPrice.signum() < 0) {
            throw new InvalidCartItemException("unitPrice must not be negative");
        }
    }

    public void removeItem(String customerId, Long productId) {
        cartRepository.findById(customerId)
                .ifPresent(cart -> removeItemFromCart(cart, productId));
    }

    private void removeItemFromCart(Cart cart, Long productId) {
        cart.removeItem(productId);
        if (cart.getItems().isEmpty()) {
            cartRepository.deleteById(cart.getCustomerId());
        } else {
            cartRepository.save(cart);
        }
    }

    public void clearCart(String customerId) {
        cartRepository.deleteById(customerId);
    }
}
