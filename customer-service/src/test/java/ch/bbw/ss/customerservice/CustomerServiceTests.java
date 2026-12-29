package ch.bbw.ss.customerservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for the business logic of issue #11, acceptance criterion 2.
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceTests {

    private static final String EMAIL = "anna.muster@example.ch";
    private static final String KEYCLOAK_USER_ID = "3f2a9c1e-7b4d-4e8a-9c1f-1a2b3c4d5e6f";

    @Mock
    private CustomerRepository customerRepository;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService(customerRepository);
    }

    @Test
    void shouldReturnCustomerWhenDataIsUnique() {
        // Given
        CreateCustomerRequest request = createRequest();
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        CustomerResponse response = customerService.createCustomer(request);

        // Then
        ArgumentCaptor<Customer> saved = ArgumentCaptor.forClass(Customer.class);
        verify(customerRepository).save(saved.capture());
        assertThat(saved.getValue().getKeycloakUserId()).isEqualTo(KEYCLOAK_USER_ID);
        assertThat(saved.getValue().getEmail()).isEqualTo(EMAIL);
        assertThat(saved.getValue().getCity()).isEqualTo("Zuerich");
        assertThat(response).isNotNull();
        assertThat(response.email()).isEqualTo(EMAIL);
        assertThat(response.lastName()).isEqualTo("Muster");
    }

    @Test
    void shouldThrowConflictWhenEmailExists() {
        // Given
        when(customerRepository.existsByEmail(EMAIL)).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> customerService.createCustomer(createRequest()))
                .isInstanceOf(CustomerConflictException.class);
        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldThrowConflictWhenKeycloakUserIdExists() {
        // Given
        when(customerRepository.existsByKeycloakUserId(KEYCLOAK_USER_ID)).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> customerService.createCustomer(createRequest()))
                .isInstanceOf(CustomerConflictException.class);
        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenCustomerDoesNotExist() {
        // Given
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> customerService.getCustomer(99L))
                .isInstanceOf(CustomerNotFoundException.class);
    }

    @Test
    void shouldThrowNotFoundWhenUpdatingUnknownCustomer() {
        // Given
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> customerService.updateCustomer(99L, updateRequest(EMAIL)))
                .isInstanceOf(CustomerNotFoundException.class);
    }

    @Test
    void shouldThrowConflictWhenEmailBelongsToOtherCustomer() {
        // Given
        String otherEmail = "beat.beispiel@example.ch";
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existingCustomer()));
        when(customerRepository.existsByEmailAndIdNot(otherEmail, 1L)).thenReturn(true);

        // When / Then
        assertThatThrownBy(() -> customerService.updateCustomer(1L, updateRequest(otherEmail)))
                .isInstanceOf(CustomerConflictException.class);
        verify(customerRepository, never()).save(any());
    }

    private static CreateCustomerRequest createRequest() {
        return new CreateCustomerRequest(KEYCLOAK_USER_ID, "Anna", "Muster", EMAIL,
                "Bahnhofstrasse 1", "8001", "Zuerich", null);
    }

    private static UpdateCustomerRequest updateRequest(String email) {
        return new UpdateCustomerRequest("Anna", "Muster", email, "Seestrasse 5", "8002", "Zuerich", null);
    }

    private static Customer existingCustomer() {
        return new Customer(KEYCLOAK_USER_ID, "Anna", "Muster", EMAIL,
                "Bahnhofstrasse 1", "8001", "Zuerich", null);
    }
}
