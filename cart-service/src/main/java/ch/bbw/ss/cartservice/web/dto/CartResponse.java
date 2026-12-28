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

    /**
     * Maps a cart to its REST response.
     *
     * <p>Acceptance criterion 2: the business logic is reachable via REST and returns DTOs
     * instead of entities.
     *
     * <p>Tests: {@code CartControllerTest#shouldReturnCartWhenGetIsCalled},
     * {@code CartControllerTest#shouldReturnUpdatedCartWhenItemIsAdded}.
     *
     * @param cart cart to map
     * @return response with customer ID, items and total
     */
    public static CartResponse from(Cart cart) {
        // TODO: Map every CartItem of the cart to a CartItemResponse including its lineTotal.
        // TODO: Return a CartResponse with the customerId, the mapped items and the total of the cart.
        throw new UnsupportedOperationException("TODO");
    }
}
