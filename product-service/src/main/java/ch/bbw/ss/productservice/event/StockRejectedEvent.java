package ch.bbw.ss.productservice.event;

/**
 * Event published on the topic {@code stock-rejected} when the stock could not be reserved.
 *
 * @param orderId ID of the order, also used as message key
 * @param reason  reason of the rejection
 */
public record StockRejectedEvent(Long orderId, String reason) {}
