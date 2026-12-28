package ch.bbw.ss.customerservice;

import org.springframework.dao.DataIntegrityViolationException;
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
     * Acceptance criterion 2 of issue #11.
     * Test: CustomerApiTests#shouldReturnNotFoundWhenIdDoesNotExist.
     *
     * @param exception the error of the customerService
     * @return a ProblemDetail with status 404
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public ProblemDetail handleNotFound(CustomerNotFoundException exception) {
        // TODO: Return a ProblemDetail with status 404 and the message of the exception.
        return null;
    }

    /**
     * Answers 409 when the email or the keycloakUserId is already in use.
     * Acceptance criterion 2 of issue #11.
     * Test: CustomerApiTests#shouldReturnConflictWhenEmailExists.
     *
     * @param exception the error of the customerService
     * @return a ProblemDetail with status 409
     */
    @ExceptionHandler(CustomerConflictException.class)
    public ProblemDetail handleConflict(CustomerConflictException exception) {
        // TODO: Return a ProblemDetail with status 409 and the message of the exception.
        return null;
    }

    /**
     * Answers 409 when two requests at the same time pass the check and the database rejects the second one.
     * Acceptance criterion 4 of issue #11.
     * Test: CustomerApiTests#shouldRejectDuplicateWhenEmailIsSavedDirectly checks the database constraint behind this case.
     *
     * @param exception the error of the database
     * @return a ProblemDetail with status 409
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException exception) {
        // TODO: Return a ProblemDetail with status 409 and a general message without customer data.
        return null;
    }
}
