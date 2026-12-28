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

    public static Cart empty(String customerId) {
        return new Cart(customerId);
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

    public void addItem(Long productId, int quantity, BigDecimal unitPrice) {
        items.stream()
                .filter(item -> productId.equals(item.getProductId()))
                .findFirst()
                .ifPresentOrElse(
                        item -> item.increaseQuantity(quantity),
                        () -> items.add(new CartItem(productId, quantity, unitPrice)));
    }

    public void removeItem(Long productId) {
        items.removeIf(item -> productId.equals(item.getProductId()));
    }

    public BigDecimal total() {
        return items.stream()
                .map(CartItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
