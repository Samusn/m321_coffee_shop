package ch.bbw.ss.orderservice.client;

import ch.bbw.ss.orderservice.client.dto.CartResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Synchronous Feign client for the cart service, resolved via Eureka. */
@FeignClient(name = "cart-service")
public interface CartClient {

    // TODO: Protect getCart with the circuit breaker "cart-service-cb" and use getCartFallback as its fallback.
    @GetMapping("/api/carts/{customerId}")
    CartResponse getCart(@PathVariable String customerId);

    /**
     * Replaces getCart when the cart service is unavailable.
     *
     * @param customerId ID of the customer
     * @param cause      reason why the call failed
     * @return never a cart, the call always ends with an exception
     */
    default CartResponse getCartFallback(String customerId, Throwable cause) {
        // TODO: Signal with a CartUnavailableException that the cart cannot be loaded, and keep the cause.
        return null;
    }
}
