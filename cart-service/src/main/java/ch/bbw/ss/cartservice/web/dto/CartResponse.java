package ch.bbw.ss.cartservice.web.dto;

import ch.bbw.ss.cartservice.domain.Cart;
import java.math.BigDecimal;
import java.util.List;

/**
 * Cart in the REST response.
 *
 * @param customerId ID of the customer
 * @param items      positions of the cart
 * @param total      sum of all line totals
 */
public record CartResponse(String customerId, List<CartItemResponse> items, BigDecimal total) {

    public static CartResponse from(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream()
                .map(item -> new CartItemResponse(
                        item.getProductId(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.lineTotal()))
                .toList();
        return new CartResponse(cart.getCustomerId(), items, cart.total());
    }
}
