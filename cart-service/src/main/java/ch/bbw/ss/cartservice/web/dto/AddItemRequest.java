package ch.bbw.ss.cartservice.web.dto;

import java.math.BigDecimal;

/**
 * Request body to add a product to a cart. The price comes from the client for now
 * and will later be loaded from the product service.
 *
 * @param productId ID of the product
 * @param quantity  quantity to add
 * @param unitPrice unit price at the time of adding
 */
public record AddItemRequest(Long productId, int quantity, BigDecimal unitPrice) {
}
