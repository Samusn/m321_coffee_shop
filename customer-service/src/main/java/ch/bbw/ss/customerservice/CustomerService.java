package ch.bbw.ss.customerservice;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for creating, reading and changing customers.
 */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * Creates a customer if email and keycloakUserId are still free.
     * Acceptance criteria 2 and 4 of issue #11.
     * Tests: CustomerServiceTests#shouldReturnCustomerWhenDataIsUnique,
     * CustomerServiceTests#shouldThrowConflictWhenEmailExists,
     * CustomerServiceTests#shouldThrowConflictWhenKeycloakUserIdExists,
     * CustomerApiTests#shouldPersistCustomerWhenRequestIsValid,
     * CustomerApiTests#shouldReturnConflictWhenEmailExists.
     *
     * @param request the data of the new customer
     * @return the stored customer
     */
    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        // TODO: Throw a CustomerConflictException if the customerRepository already knows the email.
        // TODO: Throw a CustomerConflictException if the customerRepository already knows the keycloakUserId.
        // TODO: Create a Customer from the request, save it with the customerRepository and return it as CustomerResponse.
        return null;
    }

    /**
     * Returns the customer with the given id.
     * Acceptance criterion 2 of issue #11.
     * Tests: CustomerServiceTests#shouldThrowNotFoundWhenCustomerDoesNotExist,
     * CustomerApiTests#shouldReturnCustomerWhenIdExists,
     * CustomerApiTests#shouldReturnNotFoundWhenIdDoesNotExist.
     *
     * @param id the id of the customer
     * @return the customer
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        // TODO: Load the customer with the customerRepository and return it as CustomerResponse.
        // TODO: Throw a CustomerNotFoundException if no customer exists with this id.
        return null;
    }

    /**
     * Changes all fields of a customer except the keycloakUserId.
     * Acceptance criterion 2 of issue #11.
     * Tests: CustomerServiceTests#shouldThrowNotFoundWhenUpdatingUnknownCustomer,
     * CustomerServiceTests#shouldThrowConflictWhenEmailBelongsToOtherCustomer,
     * CustomerApiTests#shouldUpdateCustomerWhenEmailIsUnchanged,
     * CustomerApiTests#shouldKeepKeycloakUserIdWhenUpdateContainsOtherValue.
     *
     * @param id      the id of the customer
     * @param request the new values
     * @return the changed customer
     */
    @Transactional
    public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        // TODO: Throw a CustomerNotFoundException if no customer exists with this id.
        // TODO: Throw a CustomerConflictException if the email belongs to another customer; the own email is no conflict.
        // TODO: Take over the new values with update on the Customer, save it and return it as CustomerResponse.
        return null;
    }
}
