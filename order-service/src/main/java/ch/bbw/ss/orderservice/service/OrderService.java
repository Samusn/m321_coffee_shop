package ch.bbw.ss.orderservice.service;

import ch.bbw.ss.orderservice.client.CartClient;
import ch.bbw.ss.orderservice.domain.Order;
import ch.bbw.ss.orderservice.domain.OrderStatus;
import ch.bbw.ss.orderservice.messaging.OrderEventPublisher;
import ch.bbw.ss.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;

/**
 * Business logic of the order: create from cart, load and change status.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartClient cartClient;
    private final OrderEventPublisher orderEventPublisher;

    public OrderService(OrderRepository orderRepository, CartClient cartClient,
                        OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.cartClient = cartClient;
        this.orderEventPublisher = orderEventPublisher;
    }

    /**
     * Creates an order from the current cart of the customer.
     *
     * @param customerId ID of the customer
     * @return the saved order
     */
    public Order createOrder(String customerId) {
        var cart = cartClient.getCart(customerId);
        if (cart == null || cart.items() == null || cart.items().isEmpty()) {
            throw new EmptyCartException("Cart of customer " + customerId + " is empty");
        }
        Order order = new Order(customerId);
        for (var item : cart.items()) {
            order.addItem(item.productId(), item.quantity(), item.unitPrice());
        }
        Order saved = orderRepository.save(order);
        orderEventPublisher.publishOrderCreated(saved);
        return saved;
    }

    /**
     * Confirms an order after the stock was reserved.
     *
     * @param orderId ID of the order
     */
    public void confirmOrder(Long orderId) {
        updateStatus(orderId, OrderStatus.BESTAETIGT);
    }

    /**
     * Rejects an order after the stock reservation failed.
     *
     * @param orderId ID of the order
     */
    public void rejectOrder(Long orderId) {
        updateStatus(orderId, OrderStatus.ABGELEHNT);
    }

    /**
     * Loads an order by its ID.
     *
     * @param id ID of the order
     * @return the found order
     */
    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order " + id + " not found"));
    }

    /**
     * Changes the status of an existing order.
     *
     * @param id     ID of the order
     * @param status the requested new status
     * @return the saved order
     */
    public Order updateStatus(Long id, OrderStatus status) {
        Order order = getOrder(id);
        order.changeStatus(status);
        return orderRepository.save(order);
    }
}
