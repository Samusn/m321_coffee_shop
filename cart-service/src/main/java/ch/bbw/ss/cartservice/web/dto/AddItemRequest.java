package ch.bbw.ss.cartservice.web.dto;

/**
 * Request body to add a product to a cart.
 *
 * @param productId ID of the product
 * @param quantity  quantity to add
 */
public record AddItemRequest(Long productId, int quantity) {
}
