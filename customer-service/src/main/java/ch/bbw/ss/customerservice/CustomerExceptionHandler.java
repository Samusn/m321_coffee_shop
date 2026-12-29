package ch.bbw.ss.customerservice;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Turns business errors of the customer service into HTTP answers.
 */
@RestControllerAdvice
public class CustomerExceptionHandler {

    /**
     * Answers 404 when a customer does not exist.
     * @param exception the error of the customerService
     * @return a ProblemDetail with status 404
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail handleNotFound(CustomerNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    /**
     * Answers 409 when the email or the keycloakUserId is already in use.
     * @param exception the error of the customerService
     * @return a ProblemDetail with status 409
     */
    @ExceptionHandler(CustomerConflictException.class)
    public ProblemDetail handleConflict(CustomerConflictException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    /**
     * Answers 409 when two requests at the same time pass the check and the database rejects the second one.
     * @param exception the error of the database
     * @return a ProblemDetail with status 409
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Email or Keycloak user is already in use");
    }
}
