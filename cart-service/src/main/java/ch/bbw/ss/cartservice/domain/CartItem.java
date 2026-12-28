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

    /**
     * Calculates the total of this position.
     *
     * <p>Acceptance criterion: the cart total is the sum of all line totals (counter-check).
     *
     * <p>Tests: {@code CartTest#shouldCalculateTotalWhenCartHasItems}.
     *
     * @return unit price multiplied by quantity
     */
    public BigDecimal lineTotal() {
        // TODO: Return unitPrice multiplied by quantity.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Increases the quantity of this position.
     *
     * <p>Acceptance criterion K1: adding the same product again sums up the quantity.
     *
     * <p>Tests: {@code CartTest#shouldSumQuantityWhenProductAlreadyInCart}.
     *
     * @param amount quantity to add
     */
    public void increaseQuantity(int amount) {
        // TODO: Add amount to quantity.
        throw new UnsupportedOperationException("TODO");
    }
}
