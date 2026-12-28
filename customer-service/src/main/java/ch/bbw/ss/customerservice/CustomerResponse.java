package ch.bbw.ss.customerservice;

/**
 * Customer data that the REST interface returns.
 */
public record CustomerResponse(
        Long id,
        String keycloakUserId,
        String firstName,
        String lastName,
        String email,
        String street,
        String zipCode,
        String city,
        String phone) {

    /**
     * Converts a customer entity into the response.
     * Acceptance criterion 2 of issue #11.
     * Tests: CustomerServiceTests#shouldReturnCustomerWhenDataIsUnique,
     * CustomerApiTests#shouldReturnCustomerWhenIdExists.
     *
     * @param customer the stored customer
     * @return the response with all fields of the customer
     */
    public static CustomerResponse from(Customer customer) {
        // TODO: Create a CustomerResponse with all fields of the customer, including id and keycloakUserId.
        return null;
    }
}
