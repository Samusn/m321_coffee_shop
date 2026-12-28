package ch.bbw.ss.cartservice.web;

import ch.bbw.ss.cartservice.service.InvalidCartItemException;
import org.springframework.http.ProblemDetail;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates cart exceptions into HTTP responses.
 */
@RestControllerAdvice
public class CartExceptionHandler {

    @ExceptionHandler(InvalidCartItemException.class)
    public ProblemDetail handleInvalidCartItem(InvalidCartItemException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    }
}
