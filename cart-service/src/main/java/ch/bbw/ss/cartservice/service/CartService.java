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

    /**
     * Loads the cart of a customer.
     *
     * <p>Acceptance criterion: a customer without a stored cart gets an empty cart,
     * nothing is saved.
     *
     * <p>Tests: {@code CartServiceTest#shouldReturnEmptyCartWhenNoCartExists}.
     *
     * @param customerId ID of the customer
     * @return stored cart or an empty cart
     */
    public Cart getCart(String customerId) {
        // TODO: Return the cart of customerId from cartRepository.
        // TODO: Edge case: when cartRepository has no cart for customerId, return an empty Cart without saving it.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Adds a product to the cart of a customer and saves the cart with a TTL.
     *
     * <p>Acceptance criteria K1 (quantity is summed up), K4 (TTL from {@code application.yml})
     * and K5 (invalid input is rejected).
     *
     * <p>Tests: {@code CartServiceTest#shouldSetTtlFromPropertiesWhenSavingCart},
     * {@code CartServiceTest#shouldThrowWhenQuantityIsZero},
     * {@code CartServiceTest#shouldThrowWhenQuantityIsNegative},
     * {@code CartServiceTest#shouldThrowWhenPriceIsNegative},
     * {@code CartServiceTest#shouldThrowWhenProductIdIsNull},
     * {@code CartIntegrationTest#shouldPersistItemWhenAddedViaRest},
     * {@code CartIntegrationTest#shouldSetExpiryWhenCartIsSaved}.
     *
     * @param customerId ID of the customer
     * @param productId  ID of the product
     * @param quantity   quantity to add, must be greater than zero
     * @param unitPrice  unit price, must not be null or negative
     * @return updated cart
     * @throws InvalidCartItemException if productId, quantity or unitPrice is invalid
     */
    public Cart addItem(String customerId, Long productId, int quantity, BigDecimal unitPrice) {
        // TODO: Edge case: throw InvalidCartItemException when productId is null.
        // TODO: Edge case: throw InvalidCartItemException when quantity is zero or negative.
        // TODO: Edge case: throw InvalidCartItemException when unitPrice is null.
        // TODO: Edge case: throw InvalidCartItemException when unitPrice is negative, zero is allowed.
        // TODO: Load the cart of customerId like getCart and add the item with productId, quantity and unitPrice.
        // TODO: Set timeToLive of the cart to the ttl of cartProperties in seconds.
        // TODO: Save the cart with cartRepository and return it.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Removes a product from the cart of a customer. The call is idempotent.
     *
     * <p>Acceptance criterion K2: removing an unknown product succeeds without error.
     *
     * <p>Tests: {@code CartTest#shouldNotChangeCartWhenRemovingUnknownProduct},
     * {@code CartControllerTest#shouldReturnNoContentWhenProductNotInCart}.
     *
     * @param customerId ID of the customer
     * @param productId  ID of the product to remove
     */
    public void removeItem(String customerId, Long productId) {
        // TODO: Load the cart of customerId from cartRepository, remove the position with productId and save the cart.
        // TODO: Edge case: when cartRepository has no cart for customerId, do nothing.
        // TODO: Edge case: when the cart has no items after removing, delete it in cartRepository instead of saving it.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Deletes the whole cart of a customer. Later called by the Kafka consumer for
     * {@code stock-reserved}.
     *
     * <p>Acceptance criterion K3: {@code clearCart} empties the cart.
     *
     * <p>Tests: {@code CartIntegrationTest#shouldRemoveCartWhenClearCartIsCalled}.
     *
     * @param customerId ID of the customer
     */
    public void clearCart(String customerId) {
        // TODO: Delete the cart of customerId in cartRepository, also when none exists.
        throw new UnsupportedOperationException("TODO");
    }
}
