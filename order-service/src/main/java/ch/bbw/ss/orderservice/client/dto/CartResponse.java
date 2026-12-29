package ch.bbw.ss.orderservice.client.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cart as returned by the cart service (own copy of the fields).
 *
 * <p>Acceptance criterion 3: the cart is fetched synchronously via Feign.
 *
 * <p>Tests: {@code CartClientTest.shouldReturnCartWhenCartServiceResponds}
 *
 * @param customerId ID of the customer
 * @param items      positions of the cart
 * @param total      sum of all line totals
 */
public record CartResponse(String customerId, List<CartItemResponse> items, BigDecimal total) {
}
