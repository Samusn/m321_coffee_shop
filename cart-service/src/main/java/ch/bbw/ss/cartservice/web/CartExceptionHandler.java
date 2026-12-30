package ch.bbw.ss.cartservice.web;

import ch.bbw.ss.cartservice.service.InvalidCartItemException;
import ch.bbw.ss.cartservice.service.ProductNotFoundException;
import ch.bbw.ss.cartservice.service.ProductUnavailableException;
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

    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail handleProductNotFound(ProductNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ProductUnavailableException.class)
    public ProblemDetail handleProductUnavailable(ProductUnavailableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }
}
