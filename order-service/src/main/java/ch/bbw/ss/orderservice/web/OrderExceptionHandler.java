package ch.bbw.ss.orderservice.web;

import ch.bbw.ss.orderservice.domain.InvalidStatusTransitionException;
import ch.bbw.ss.orderservice.service.EmptyCartException;
import ch.bbw.ss.orderservice.service.OrderNotFoundException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates order exceptions into HTTP responses as ProblemDetail.
 */
@RestControllerAdvice
public class OrderExceptionHandler {

    /**
     * Acceptance criterion 2b: an empty cart returns 400.
     *
     * <p>Tests: {@code OrderControllerTest.shouldReturnBadRequestWhenCartIsEmpty}
     */
    @ExceptionHandler(EmptyCartException.class)
    public ProblemDetail handleEmptyCart(EmptyCartException ex) {
        // TODO: Return a ProblemDetail with status 400 and the message of ex.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Acceptance criterion 2b: an unknown ID returns 404.
     *
     * <p>Tests: {@code OrderControllerTest.shouldReturnNotFoundWhenOrderDoesNotExist}
     */
    @ExceptionHandler(OrderNotFoundException.class)
    public ProblemDetail handleOrderNotFound(OrderNotFoundException ex) {
        // TODO: Return a ProblemDetail with status 404 and the message of ex.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Acceptance criterion 2a: an invalid status transition returns 409.
     *
     * <p>Tests: {@code OrderControllerTest.shouldReturnConflictWhenStatusTransitionIsInvalid}
     */
    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ProblemDetail handleInvalidStatusTransition(InvalidStatusTransitionException ex) {
        // TODO: Return a ProblemDetail with status 409 and the message of ex.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Acceptance criterion 2b: an invalid request body returns 400.
     *
     * <p>Tests: {@code OrderControllerTest.shouldReturnBadRequestWhenCustomerIdIsBlank},
     * {@code OrderControllerTest.shouldReturnBadRequestWhenStatusIsMissing}
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        // TODO: Return a ProblemDetail with status 400 and a detail naming the invalid fields.
        throw new UnsupportedOperationException("TODO");
    }
}
