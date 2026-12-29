package ch.bbw.ss.orderservice.domain;

/**
 * Thrown when an order status change is not allowed. Translated to 409 Conflict.
 *
 * <p>Acceptance criterion 2a: an invalid transition returns 409.
 *
 * <p>Tests: {@code OrderTest.shouldThrowWhenTransitionIsInvalid},
 * {@code OrderControllerTest.shouldReturnConflictWhenStatusTransitionIsInvalid}
 */
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
