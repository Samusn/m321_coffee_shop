package ch.bbw.ss.orderservice.event;

import java.util.List;

/**
 * Event published on the topic {@code order-created} after an order was saved.
 *
 * @param orderId    ID of the saved order, also used as message key
 * @param customerId ID of the customer
 * @param items      ordered positions
 */
public record OrderCreatedEvent(Long orderId, String customerId, List<OrderItemEvent> items) {}
