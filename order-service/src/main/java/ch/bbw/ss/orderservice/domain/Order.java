package ch.bbw.ss.orderservice.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Order of one customer, stored in the order database. The table is named
 * {@code orders} because {@code order} is a reserved SQL word.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private Instant createdAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "order_id")
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {
    }

    /**
     * Creates a new order for the given customer.
     *
     * @param customerId ID of the customer
     */
    public Order(String customerId) {
        this.customerId = customerId;
        this.status = OrderStatus.NEU;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    /**
     * Appends a position to the order.
     *
     * @param productId ID of the product
     * @param quantity  ordered quantity
     * @param unitPrice unit price from the cart
     */
    public void addItem(Long productId, int quantity, BigDecimal unitPrice) {
        items.add(new OrderItem(productId, quantity, unitPrice));
    }

    /**
     * Changes the status of the order.
     *
     * @param target the requested new status
     */
    public void changeStatus(OrderStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidStatusTransitionException(
                    "Transition from " + status + " to " + target + " is not allowed");
        }
        this.status = target;
    }

    /**
     * Calculates the total of the order.
     *
     * @return sum of lineTotal of all items
     */
    public BigDecimal total() {
        return items.stream()
                .map(OrderItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
