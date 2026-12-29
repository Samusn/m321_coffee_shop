package ch.bbw.ss.customerservice;

/**
 * Thrown when the email or the keycloakUserId already belongs to another customer.
 */
public class CustomerConflictException extends RuntimeException {

    public CustomerConflictException(String message) {
        super(message);
    }
}
