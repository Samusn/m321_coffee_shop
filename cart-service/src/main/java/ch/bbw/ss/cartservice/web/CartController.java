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
 */
@RestController
@RequestMapping("/api/carts")
@Tag(name = "Cart", description = "Manage the cart of a customer")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get cart", description = "Returns the cart of a customer, empty if none exists")
    public ResponseEntity<CartResponse> getCart(@PathVariable String customerId) {
        return ResponseEntity.ok(CartResponse.from(cartService.getCart(customerId)));
    }

    @PostMapping("/{customerId}/items")
    @Operation(summary = "Add item", description = "Adds a product to the cart, the quantity is summed up if it already exists")
    public ResponseEntity<CartResponse> addItem(@PathVariable String customerId, @RequestBody AddItemRequest request) {
        var cart = cartService.addItem(customerId, request.productId(), request.quantity(), request.unitPrice());
        return ResponseEntity.ok(CartResponse.from(cart));
    }

    @DeleteMapping("/{customerId}/items/{productId}")
    @Operation(summary = "Remove item", description = "Removes a product from the cart, always responds with 204")
    public ResponseEntity<Void> removeItem(@PathVariable String customerId, @PathVariable Long productId) {
        cartService.removeItem(customerId, productId);
        return ResponseEntity.noContent().build();
    }
}
