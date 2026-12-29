package ch.bbw.ss.orderservice.client.dto;

import java.math.BigDecimal;

/**
 * One cart position as returned by the cart service (own copy of the fields).
 *
 * <p>Acceptance criterion 3: the cart is fetched synchronously via Feign.
 *
 * <p>Tests: {@code CartClientTest.shouldReturnCartWhenCartServiceResponds}
 *
 * @param productId ID of the product
 * @param quantity  quantity in the cart
 * @param unitPrice unit price at the time of adding
 * @param lineTotal unit price multiplied by quantity
 */
public record CartItemResponse(Long productId, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
}
