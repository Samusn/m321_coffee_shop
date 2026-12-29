package ch.bbw.ss.orderservice.service;

/**
 * Thrown when an order is placed for an empty cart. Translated to 400 Bad Request.
 *
 * <p>Acceptance criterion 2b: an empty cart returns 400.
 *
 * <p>Tests: {@code OrderServiceTest.shouldThrowEmptyCartExceptionWhenCartIsEmpty},
 * {@code OrderControllerTest.shouldReturnBadRequestWhenCartIsEmpty}
 */
public class EmptyCartException extends RuntimeException {

    public EmptyCartException(String message) {
        super(message);
    }
}
