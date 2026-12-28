package ch.bbw.ss.cartservice.service;

/**
 * Thrown when a cart item has an invalid product ID, quantity or unit price.
 *
 * <p>Acceptance criterion K5: invalid input results in status 400.
 *
 * <p>Tests: {@code CartServiceTest#shouldThrowWhenQuantityIsZero},
 * {@code CartServiceTest#shouldThrowWhenQuantityIsNegative},
 * {@code CartServiceTest#shouldThrowWhenPriceIsNegative},
 * {@code CartServiceTest#shouldThrowWhenProductIdIsNull},
 * {@code CartControllerTest#shouldReturnBadRequestWhenQuantityIsInvalid}.
 */
public class InvalidCartItemException extends RuntimeException {

    public InvalidCartItemException(String message) {
        super(message);
    }
}
