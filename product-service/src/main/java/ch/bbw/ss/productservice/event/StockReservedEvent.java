package ch.bbw.ss.productservice.event;

/**
 * Event published on the topic {@code stock-reserved} after the stock of all positions was reduced.
 *
 * @param orderId    ID of the order, also used as message key
 * @param customerId ID of the customer
 */
public record StockReservedEvent(Long orderId, String customerId) {}
