package ch.bbw.ss.customerservice;

/**
 * Thrown when no customer exists with the requested id.
 */
public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(Long id) {
        super("Customer " + id + " not found");
    }
}
