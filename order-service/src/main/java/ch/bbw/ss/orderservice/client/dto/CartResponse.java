package ch.bbw.ss.orderservice.client.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cart as returned by the cart service (own copy of the fields).
 *
 * @param customerId ID of the customer
 * @param items      positions of the cart
 * @param total      sum of all line totals
 */
public record CartResponse(String customerId, List<CartItemResponse> items, BigDecimal total) {
}
