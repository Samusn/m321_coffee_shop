package ch.bbw.ss.customerservice;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data for creating a customer. The keycloakUserId comes from the body until issue #15 reads it from the JWT.
 */
public record CreateCustomerRequest(
        @NotBlank @Size(max = 255) String keycloakUserId,
        @NotBlank @Size(max = 255) String firstName,
        @NotBlank @Size(max = 255) String lastName,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 255) String street,
        @NotBlank @Size(max = 255) String zipCode,
        @NotBlank @Size(max = 255) String city,
        @Size(max = 255) String phone) {
}
