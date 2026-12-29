package ch.bbw.ss.orderservice.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

/**
 * One position of an order, copied from the cart when the order is created.
 */
@Entity
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;

    private int quantity;

    private BigDecimal unitPrice;

    protected OrderItem() {
    }

    public OrderItem(Long productId, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Long getId() {
        return id;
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
     * <p>Acceptance criterion 2: the order total is the sum of all line totals.
     *
     * <p>Tests: {@code OrderTest.shouldCalculateTotalWhenItemsArePresent}
     *
     * @return unitPrice multiplied by quantity
     */
    public BigDecimal lineTotal() {
        // TODO: Return unitPrice multiplied by quantity.
        throw new UnsupportedOperationException("TODO");
    }
}
