package ch.bbw.ss.cartservice.domain;

import java.math.BigDecimal;

/**
 * One position in a cart: product, quantity and the unit price at the time it was added.
 */
public class CartItem {

    private final Long productId;
    private int quantity;
    private final BigDecimal unitPrice;

    public CartItem(Long productId, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public void increaseQuantity(int amount) {
        quantity += amount;
    }
}
