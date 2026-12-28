package ch.bbw.ss.productservice.web;

import ch.bbw.ss.productservice.service.ProductNotFoundException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Translates product exceptions into HTTP responses.
 */
@RestControllerAdvice
public class ProductExceptionHandler {

    /**
     * Maps an unknown product to 404.
     *
     * <p>Acceptance criterion 2.
     * Tests: {@code ProductControllerTest#shouldReturnNotFoundWhenProductDoesNotExist},
     * {@code ProductControllerTest#shouldReturnNotFoundWhenUpdatingUnknownProduct}.
     */
    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail handleNotFound(ProductNotFoundException ex) {
        // TODO: Return a ProblemDetail with status 404 and the message of the exception as detail.
        return null;
    }

    /**
     * Maps a failed bean validation to 400.
     *
     * <p>Acceptance criterion 7.
     * Tests: {@code ProductControllerTest#shouldReturnBadRequestWhenNameIsBlank},
     * {@code ProductControllerTest#shouldReturnBadRequestWhenPriceIsNotPositive},
     * {@code ProductControllerTest#shouldReturnBadRequestWhenStockIsNegative}.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        // TODO: Return a ProblemDetail with status 400 and a detail naming the invalid fields.
        return null;
    }
}
