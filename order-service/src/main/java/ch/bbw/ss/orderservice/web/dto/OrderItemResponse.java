package ch.bbw.ss.orderservice.web.dto;

import ch.bbw.ss.orderservice.domain.OrderItem;
import java.math.BigDecimal;

/**
 * One order position in the REST response.
 *
 * <p>Acceptance criterion 2: the order is returned via REST.
 *
 * <p>Tests: {@code OrderControllerTest.shouldReturnOrderWhenGetIsCalled}
 *
 * @param productId ID of the product
 * @param quantity  ordered quantity
 * @param unitPrice unit price at the time of ordering
 * @param lineTotal unit price multiplied by quantity
 */
public record OrderItemResponse(Long productId, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {

    public static OrderItemResponse from(OrderItem item) {
        // TODO: Map productId, quantity, unitPrice and lineTotal of item into a new OrderItemResponse.
        throw new UnsupportedOperationException("TODO");
    }
}
