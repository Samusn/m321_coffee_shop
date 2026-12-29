package ch.bbw.ss.cartservice.event;

/**
 * Event consumed from the topic {@code stock-reserved}: the order of the customer was accepted.
 *
 * @param orderId    ID of the order
 * @param customerId ID of the customer whose cart is cleared
 */
public record StockReservedEvent(Long orderId, String customerId) {}
