package ch.bbw.ss.orderservice.service;

import ch.bbw.ss.orderservice.client.CartClient;
import ch.bbw.ss.orderservice.domain.Order;
import ch.bbw.ss.orderservice.domain.OrderStatus;
import ch.bbw.ss.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;

/**
 * Business logic of the order: create from cart, load and change status.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartClient cartClient;

    public OrderService(OrderRepository orderRepository, CartClient cartClient) {
        this.orderRepository = orderRepository;
        this.cartClient = cartClient;
    }

    /**
     * Creates an order from the current cart of the customer.
     *
     * <p>Acceptance criterion 2, 2b, 3: the cart is fetched via Feign, an empty cart returns 400.
     *
     * <p>Tests: {@code OrderServiceTest.shouldCreateOrderWithCartItemsWhenCartIsNotEmpty},
     * {@code OrderServiceTest.shouldThrowEmptyCartExceptionWhenCartIsEmpty}
     *
     * @param customerId ID of the customer
     * @return the saved order
     */
    public Order createOrder(String customerId) {
        // TODO: Fetch the cart of customerId via cartClient.
        // TODO: Throw EmptyCartException when the cart has no items.
        // TODO: Throw EmptyCartException when the cart or its items are null.
        // TODO: Create a new Order for customerId and add every cart item with productId, quantity and unitPrice via addItem.
        // TODO: Save the order with orderRepository and return the saved order.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Loads an order by its ID.
     *
     * <p>Acceptance criterion 2b: an unknown ID returns 404.
     *
     * <p>Tests: {@code OrderServiceTest.shouldThrowOrderNotFoundExceptionWhenOrderDoesNotExist}
     *
     * @param id ID of the order
     * @return the found order
     */
    public Order getOrder(Long id) {
        // TODO: Return the order with the given id from orderRepository.
        // TODO: Throw OrderNotFoundException when no order with the given id exists.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Changes the status of an existing order.
     *
     * <p>Acceptance criterion 2a: only allowed transitions are accepted, otherwise 409.
     *
     * <p>Tests: {@code OrderServiceTest.shouldUpdateStatusWhenTransitionIsValid},
     * {@code OrderServiceTest.shouldThrowWhenStatusTransitionIsInvalid}
     *
     * @param id     ID of the order
     * @param status the requested new status
     * @return the saved order
     */
    public Order updateStatus(Long id, OrderStatus status) {
        // TODO: Load the order via getOrder.
        // TODO: Change the status of the order via changeStatus.
        // TODO: Save the order with orderRepository and return the saved order.
        throw new UnsupportedOperationException("TODO");
    }
}
