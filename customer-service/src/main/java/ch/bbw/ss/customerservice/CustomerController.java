package ch.bbw.ss.customerservice;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST interface for customers, reachable through the gateway under /api/customers.
 */
@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customers", description = "Manage customer data")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Creates a customer.
     * Acceptance criteria 2 and 5 of issue #11.
     * Tests: CustomerApiTests#shouldPersistCustomerWhenRequestIsValid,
     * CustomerApiTests#shouldReturnBadRequestWhenInputIsInvalid,
     * CustomerApiTests#shouldReturnConflictWhenEmailExists.
     *
     * @param request the data of the new customer
     * @return 201 with the new customer and its address in the Location header
     */
    @PostMapping
    @Operation(summary = "Create a customer")
    @ApiResponse(responseCode = "201", description = "Customer created")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "409", description = "Email or Keycloak user already in use")
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        // TODO: Create the customer with the customerService and answer 201 with the new customer.
        // TODO: Set the Location header to the address of the new customer, for example /api/customers/1.
        return null;
    }

    /**
     * Returns a customer.
     * Acceptance criteria 2 and 5 of issue #11.
     * Tests: CustomerApiTests#shouldReturnCustomerWhenIdExists,
     * CustomerApiTests#shouldReturnNotFoundWhenIdDoesNotExist.
     *
     * @param id the id of the customer
     * @return the customer
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get a customer")
    @ApiResponse(responseCode = "200", description = "Customer found")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    public CustomerResponse getCustomer(@PathVariable Long id) {
        // TODO: Return the customer that the customerService finds for this id.
        return null;
    }

    /**
     * Changes a customer.
     * Acceptance criteria 2 and 5 of issue #11.
     * Tests: CustomerApiTests#shouldUpdateCustomerWhenEmailIsUnchanged,
     * CustomerApiTests#shouldKeepKeycloakUserIdWhenUpdateContainsOtherValue.
     *
     * @param id      the id of the customer
     * @param request the new values
     * @return the changed customer
     */
    @PutMapping("/{id}")
    @Operation(summary = "Change a customer")
    @ApiResponse(responseCode = "200", description = "Customer changed")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Customer not found")
    @ApiResponse(responseCode = "409", description = "Email already in use")
    public CustomerResponse updateCustomer(@PathVariable Long id, @Valid @RequestBody UpdateCustomerRequest request) {
        // TODO: Change the customer with the customerService and return the result.
        return null;
    }
}
