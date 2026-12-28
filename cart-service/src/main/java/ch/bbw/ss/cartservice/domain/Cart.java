package ch.bbw.ss.cartservice.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

/**
 * Cart of one customer, stored in Redis with the customer ID as key.
 */
@RedisHash("carts")
public class Cart {

    @Id
    private final String customerId;

    private List<CartItem> items = new ArrayList<>();

    /** Time to live in seconds, used by Redis as expiry of the cart. */
    @TimeToLive
    private Long timeToLive;

    public Cart(String customerId) {
        this.customerId = customerId;
    }

    /**
     * Creates an empty cart for a customer.
     *
     * <p>Acceptance criterion: a customer without a stored cart gets an empty cart.
     *
     * <p>Tests: {@code CartTest#shouldReturnZeroTotalWhenCartIsEmpty},
     * {@code CartServiceTest#shouldReturnEmptyCartWhenNoCartExists}.
     *
     * @param customerId ID of the customer
     * @return new cart without items
     */
    public static Cart empty(String customerId) {
        // TODO: Return a new Cart for customerId without items.
        throw new UnsupportedOperationException("TODO");
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public Long getTimeToLive() {
        return timeToLive;
    }

    public void setTimeToLive(Long timeToLive) {
        this.timeToLive = timeToLive;
    }

    /**
     * Adds a product to the cart.
     *
     * <p>Acceptance criterion K1: adding the same product again sums up the quantity,
     * the first unit price stays.
     *
     * <p>Tests: {@code CartTest#shouldAddNewItemWhenProductNotInCart},
     * {@code CartTest#shouldSumQuantityWhenProductAlreadyInCart}.
     *
     * @param productId ID of the product
     * @param quantity  quantity to add
     * @param unitPrice unit price at the time of adding
     */
    public void addItem(Long productId, int quantity, BigDecimal unitPrice) {
        // TODO: Add a new CartItem to items when no position with productId exists yet.
        // TODO: Edge case: when a position with productId already exists, increase its quantity and keep its unitPrice.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Removes a product from the cart.
     *
     * <p>Acceptance criterion K2: removing an unknown product changes nothing.
     *
     * <p>Tests: {@code CartTest#shouldNotChangeCartWhenRemovingUnknownProduct}.
     *
     * @param productId ID of the product to remove
     */
    public void removeItem(Long productId) {
        // TODO: Remove the position with productId from items.
        // TODO: Edge case: when no position with productId exists, leave items unchanged.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Calculates the total of the cart.
     *
     * <p>Acceptance criterion: the total is the sum of all line totals (counter-check).
     *
     * <p>Tests: {@code CartTest#shouldReturnZeroTotalWhenCartIsEmpty},
     * {@code CartTest#shouldCalculateTotalWhenCartHasItems}.
     *
     * @return sum of all line totals
     */
    public BigDecimal total() {
        // TODO: Return the sum of lineTotal of all items.
        // TODO: Edge case: return zero when items is empty.
        throw new UnsupportedOperationException("TODO");
    }
}
