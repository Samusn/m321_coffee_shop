package ch.bbw.ss.cartservice.client.dto;

import java.math.BigDecimal;

/**
 * Product as returned by the product service, reduced to the fields the cart needs.
 *
 * @param id    ID of the product
 * @param price current price of the product
 */
public record ProductResponse(Long id, BigDecimal price) {
}
