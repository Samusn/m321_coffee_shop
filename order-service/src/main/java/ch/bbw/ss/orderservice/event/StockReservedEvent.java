package ch.bbw.ss.orderservice.event;

/**
 * Event consumed from the topic {@code stock-reserved}: the stock for the order was reserved.
 *
 * @param orderId    ID of the order
 * @param customerId ID of the customer
 */
public record StockReservedEvent(Long orderId, String customerId) {}
