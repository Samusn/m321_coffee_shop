package ch.bbw.ss.cartservice.web.dto;

import java.math.BigDecimal;

/**
 * One cart position in the REST response.
 *
 * @param productId ID of the product
 * @param quantity  quantity in the cart
 * @param unitPrice unit price at the time of adding
 * @param lineTotal unit price multiplied by quantity
 */
public record CartItemResponse(Long productId, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
}
