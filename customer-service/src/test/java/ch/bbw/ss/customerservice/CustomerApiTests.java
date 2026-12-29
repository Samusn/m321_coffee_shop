package ch.bbw.ss.customerservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests for issue #11 over the REST interface with a real PostgreSQL database (acceptance criteria 2, 4 and 5).
 */
@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CustomerApiTests {

    private static final String KEYCLOAK_USER_ID = "3f2a9c1e-7b4d-4e8a-9c1f-1a2b3c4d5e6f";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void cleanDatabase() {
        customerRepository.deleteAll();
    }

    @Test
    void shouldPersistCustomerWhenRequestIsValid() throws Exception {
        // Given
        String body = createJson(KEYCLOAK_USER_ID, "Muster", "anna.muster@example.ch");

        // When / Then
        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/api/customers/\\d+")))
                .andExpect(jsonPath("$.email").value("anna.muster@example.ch"));
        assertThat(customerRepository.findAll())
                .singleElement()
                .satisfies(customer -> {
                    assertThat(customer.getKeycloakUserId()).isEqualTo(KEYCLOAK_USER_ID);
                    assertThat(customer.getPhone()).isNull();
                });
    }

    @Test
    void shouldReturnCustomerWhenIdExists() throws Exception {
        // Given
        Customer saved = customerRepository.save(customer(KEYCLOAK_USER_ID, "anna.muster@example.ch"));

        // When / Then
        mockMvc.perform(get("/api/customers/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.keycloakUserId").value(KEYCLOAK_USER_ID))
                .andExpect(jsonPath("$.lastName").value("Muster"))
                .andExpect(jsonPath("$.city").value("Zuerich"));
    }

    @Test
    void shouldUpdateCustomerWhenEmailIsUnchanged() throws Exception {
        // Given
        Customer saved = customerRepository.save(customer(KEYCLOAK_USER_ID, "anna.muster@example.ch"));
        String body = updateJson("anna.muster@example.ch", "Bern", "");

        // When / Then
        mockMvc.perform(put("/api/customers/{id}", saved.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Bern"));
        assertThat(customerRepository.findById(saved.getId()))
                .hasValueSatisfying(customer -> assertThat(customer.getCity()).isEqualTo("Bern"));
    }

    @Test
    void shouldKeepKeycloakUserIdWhenUpdateContainsOtherValue() throws Exception {
        // Given
        Customer saved = customerRepository.save(customer(KEYCLOAK_USER_ID, "anna.muster@example.ch"));
        String body = updateJson("anna.muster@example.ch", "Bern", "\"keycloakUserId\": \"other-user\",");

        // When / Then
        mockMvc.perform(put("/api/customers/{id}", saved.getId()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keycloakUserId").value(KEYCLOAK_USER_ID));
        assertThat(customerRepository.findById(saved.getId()))
                .hasValueSatisfying(customer -> assertThat(customer.getKeycloakUserId()).isEqualTo(KEYCLOAK_USER_ID));
    }

    @ParameterizedTest
    @MethodSource("invalidCreateRequests")
    void shouldReturnBadRequestWhenInputIsInvalid(String body) throws Exception {
        // Given: an invalid request body

        // When / Then
        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        assertThat(customerRepository.count()).isZero();
    }

    @Test
    void shouldReturnNotFoundWhenIdDoesNotExist() throws Exception {
        // Given: an empty database

        // When / Then
        mockMvc.perform(get("/api/customers/{id}", 999999))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnConflictWhenEmailExists() throws Exception {
        // Given
        customerRepository.save(customer(KEYCLOAK_USER_ID, "anna.muster@example.ch"));
        String body = createJson("other-user", "Beispiel", "anna.muster@example.ch");

        // When / Then
        mockMvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
        assertThat(customerRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldRejectDuplicateWhenEmailIsSavedDirectly() {
        // Given
        customerRepository.saveAndFlush(customer(KEYCLOAK_USER_ID, "anna.muster@example.ch"));

        // When / Then
        assertThatThrownBy(() -> customerRepository.saveAndFlush(customer("other-user", "anna.muster@example.ch")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldDocumentEndpointsWhenApiDocsAreRequested() throws Exception {
        // Given: the running service

        // When / Then
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/customers'].post").exists())
                .andExpect(jsonPath("$.paths['/api/customers/{id}'].get").exists())
                .andExpect(jsonPath("$.paths['/api/customers/{id}'].put").exists());
    }

    static Stream<Arguments> invalidCreateRequests() {
        return Stream.of(
                Arguments.of(createJson(KEYCLOAK_USER_ID, "", "anna.muster@example.ch")),
                Arguments.of(createJson(KEYCLOAK_USER_ID, "Muster", "no-email")),
                Arguments.of(createJson(KEYCLOAK_USER_ID, "Muster", "a".repeat(250) + "@example.ch")));
    }

    private static Customer customer(String keycloakUserId, String email) {
        return new Customer(keycloakUserId, "Anna", "Muster", email, "Bahnhofstrasse 1", "8001", "Zuerich", null);
    }

    private static String createJson(String keycloakUserId, String lastName, String email) {
        return """
                {
                  "keycloakUserId": "%s",
                  "firstName": "Anna",
                  "lastName": "%s",
                  "email": "%s",
                  "street": "Bahnhofstrasse 1",
                  "zipCode": "8001",
                  "city": "Zuerich"
                }
                """.formatted(keycloakUserId, lastName, email);
    }

    private static String updateJson(String email, String city, String extraField) {
        return """
                {
                  %s
                  "firstName": "Anna",
                  "lastName": "Muster",
                  "email": "%s",
                  "street": "Bahnhofstrasse 1",
                  "zipCode": "8001",
                  "city": "%s"
                }
                """.formatted(extraField, email, city);
    }
}
