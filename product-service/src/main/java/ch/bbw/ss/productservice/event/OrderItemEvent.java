package ch.bbw.ss.productservice.event;

/**
 * One position inside an {@link OrderCreatedEvent}.
 *
 * @param productId ID of the ordered product
 * @param quantity  ordered quantity
 */
public record OrderItemEvent(Long productId, int quantity) {}
