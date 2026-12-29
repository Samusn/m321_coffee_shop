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
     * @param customer the stored customer
     * @return the response with all fields of the customer
     */
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getKeycloakUserId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getStreet(),
                customer.getZipCode(),
                customer.getCity(),
                customer.getPhone());
    }
}
