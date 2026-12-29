package ch.bbw.ss.orderservice.event;

/**
 * Event consumed from the topic {@code stock-rejected}: the stock for the order could not be reserved.
 *
 * @param orderId ID of the order
 * @param reason  reason of the rejection
 */
public record StockRejectedEvent(Long orderId, String reason) {}
