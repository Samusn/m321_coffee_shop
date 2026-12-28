package ch.bbw.ss.cartservice.web;

import ch.bbw.ss.cartservice.service.CartService;
import ch.bbw.ss.cartservice.web.dto.AddItemRequest;
import ch.bbw.ss.cartservice.web.dto.CartResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints of the cart service.
 *
 * <p>Acceptance criteria 2 (REST), 5 (Swagger) and 6 (reachable via gateway, blocked until
 * the gateway module exists).
 *
 * <p>Tests: {@code CartIntegrationTest#shouldExposeCartEndpointsWhenApiDocsIsRequested}.
 */
@RestController
@RequestMapping("/api/carts")
@Tag(name = "Cart", description = "Manage the cart of a customer")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * Returns the cart of a customer.
     *
     * <p>Acceptance criterion 2: the cart is readable via REST with status 200.
     *
     * <p>Tests: {@code CartControllerTest#shouldReturnCartWhenGetIsCalled}.
     *
     * @param customerId ID of the customer
     * @return cart of the customer, empty if none exists
     */
    @GetMapping("/{customerId}")
    @Operation(summary = "Get cart", description = "Returns the cart of a customer, empty if none exists")
    public ResponseEntity<CartResponse> getCart(@PathVariable String customerId) {
        // TODO: Load the cart of customerId via cartService and return it as CartResponse with status 200.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Adds a product to the cart of a customer.
     *
     * <p>Acceptance criteria 2 (REST, status 200 with updated cart), K1 (quantity is summed up)
     * and K5 (invalid input results in 400 via {@link CartExceptionHandler}).
     *
     * <p>Tests: {@code CartControllerTest#shouldReturnUpdatedCartWhenItemIsAdded},
     * {@code CartControllerTest#shouldReturnBadRequestWhenQuantityIsInvalid},
     * {@code CartIntegrationTest#shouldPersistItemWhenAddedViaRest}.
     *
     * @param customerId ID of the customer
     * @param request    product, quantity and unit price
     * @return updated cart
     */
    @PostMapping("/{customerId}/items")
    @Operation(summary = "Add item", description = "Adds a product to the cart, the quantity is summed up if it already exists")
    public ResponseEntity<CartResponse> addItem(@PathVariable String customerId, @RequestBody AddItemRequest request) {
        // TODO: Add the item from request to the cart of customerId via cartService and return the updated cart as CartResponse with status 200.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Removes a product from the cart of a customer.
     *
     * <p>Acceptance criterion K2: the response is always 204, also when the product is not in the cart.
     *
     * <p>Tests: {@code CartControllerTest#shouldReturnNoContentWhenProductNotInCart}.
     *
     * @param customerId ID of the customer
     * @param productId  ID of the product to remove
     * @return empty response with status 204
     */
    @DeleteMapping("/{customerId}/items/{productId}")
    @Operation(summary = "Remove item", description = "Removes a product from the cart, always responds with 204")
    public ResponseEntity<Void> removeItem(@PathVariable String customerId, @PathVariable Long productId) {
        // TODO: Remove the product with productId from the cart of customerId via cartService and return status 204.
        throw new UnsupportedOperationException("TODO");
    }
}
