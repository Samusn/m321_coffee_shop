package ch.bbw.ss.orderservice.web.dto;

import ch.bbw.ss.orderservice.domain.Order;
import ch.bbw.ss.orderservice.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Order in the REST response.
 *
 * @param id         ID of the order
 * @param customerId ID of the customer
 * @param status     current status
 * @param createdAt  creation time
 * @param items      positions of the order
 * @param total      sum of all line totals
 */
public record OrderResponse(
        Long id,
        String customerId,
        OrderStatus status,
        Instant createdAt,
        List<OrderItemResponse> items,
        BigDecimal total) {

    public static OrderResponse from(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(OrderItemResponse::from)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getStatus(),
                order.getCreatedAt(),
                itemResponses,
                order.total());
    }
}
