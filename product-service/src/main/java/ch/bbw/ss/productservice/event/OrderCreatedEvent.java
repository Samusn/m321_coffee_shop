package ch.bbw.ss.productservice.event;

import java.util.List;

/**
 * Event consumed from the topic {@code order-created}.
 *
 * @param orderId    ID of the order
 * @param customerId ID of the customer
 * @param items      ordered positions
 */
public record OrderCreatedEvent(Long orderId, String customerId, List<OrderItemEvent> items) {}
