package ch.bbw.ss.orderservice.service;

/**
 * Thrown when no order exists for the given ID. Translated to 404 Not Found.
 *
 * <p>Acceptance criterion 2b: an unknown ID returns 404.
 *
 * <p>Tests: {@code OrderServiceTest.shouldThrowOrderNotFoundExceptionWhenOrderDoesNotExist},
 * {@code OrderControllerTest.shouldReturnNotFoundWhenOrderDoesNotExist}
 */
public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(String message) {
        super(message);
    }
}
