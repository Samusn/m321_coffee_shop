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
     * <p>Acceptance criterion 2a: a new order starts with status NEU.
     *
     * <p>Tests: {@code OrderTest.shouldHaveStatusNeuWhenCreated}
     *
     * @param customerId ID of the customer
     */
    public Order(String customerId) {
        this.customerId = customerId;
        // TODO: Set status to NEU.
        // TODO: Set createdAt to the current time.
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
     * <p>Acceptance criterion 2, 3: the positions of the cart are copied into the order.
     *
     * <p>Tests: {@code OrderTest.shouldCalculateTotalWhenItemsArePresent},
     * {@code OrderServiceTest.shouldCreateOrderWithCartItemsWhenCartIsNotEmpty}
     *
     * @param productId ID of the product
     * @param quantity  ordered quantity
     * @param unitPrice unit price from the cart
     */
    public void addItem(Long productId, int quantity, BigDecimal unitPrice) {
        // TODO: Append a new OrderItem with productId, quantity and unitPrice to items.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Changes the status of the order.
     *
     * <p>Acceptance criterion 2a: only allowed transitions are accepted, otherwise 409.
     *
     * <p>Tests: {@code OrderTest.shouldChangeStatusWhenTransitionIsValid},
     * {@code OrderTest.shouldThrowWhenTransitionIsInvalid}
     *
     * @param target the requested new status
     */
    public void changeStatus(OrderStatus target) {
        // TODO: Set status to target when status allows it via canTransitionTo.
        // TODO: Throw InvalidStatusTransitionException when canTransitionTo returns false.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Calculates the total of the order.
     *
     * <p>Acceptance criterion 2: the total is the sum of all line totals.
     *
     * <p>Tests: {@code OrderTest.shouldCalculateTotalWhenItemsArePresent}
     *
     * @return sum of lineTotal of all items
     */
    public BigDecimal total() {
        // TODO: Return the sum of lineTotal of all items.
        // TODO: Return zero when items is empty.
        throw new UnsupportedOperationException("TODO");
    }
}
