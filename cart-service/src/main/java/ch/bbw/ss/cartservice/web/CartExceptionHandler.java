package ch.bbw.ss.cartservice.web;

import ch.bbw.ss.cartservice.service.InvalidCartItemException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates cart exceptions into HTTP responses.
 */
@RestControllerAdvice
public class CartExceptionHandler {

    /**
     * Handles invalid cart items.
     *
     * <p>Acceptance criterion K5: invalid input results in status 400.
     *
     * <p>Tests: {@code CartControllerTest#shouldReturnBadRequestWhenQuantityIsInvalid}.
     *
     * @param ex exception with the reason of the invalid input
     * @return problem detail with status 400
     */
    @ExceptionHandler(InvalidCartItemException.class)
    public ProblemDetail handleInvalidCartItem(InvalidCartItemException ex) {
        // TODO: Return a ProblemDetail with status 400 and the message of ex as detail.
        throw new UnsupportedOperationException("TODO");
    }
}
