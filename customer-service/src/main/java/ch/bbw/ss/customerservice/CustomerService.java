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
     * @param request the data of the new customer
     * @return the stored customer
     */
    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new CustomerConflictException("Email is already in use");
        }
        if (customerRepository.existsByKeycloakUserId(request.keycloakUserId())) {
            throw new CustomerConflictException("Keycloak user already has a customer");
        }
        Customer customer = new Customer(request.keycloakUserId(), request.firstName(), request.lastName(),
                request.email(), request.street(), request.zipCode(), request.city(), request.phone());
        return CustomerResponse.from(customerRepository.save(customer));
    }

    /**
     * Returns the customer with the given id.
     * @param id the id of the customer
     * @return the customer
     */
    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        return CustomerResponse.from(findCustomer(id));
    }

    /**
     * Changes all fields of a customer except the keycloakUserId.
     * @param id      the id of the customer
     * @param request the new values
     * @return the changed customer
     */
    @Transactional
    public CustomerResponse updateCustomer(Long id, UpdateCustomerRequest request) {
        Customer customer = findCustomer(id);
        if (customerRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new CustomerConflictException("Email is already in use");
        }
        customer.update(request);
        return CustomerResponse.from(customerRepository.save(customer));
    }

    private Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
