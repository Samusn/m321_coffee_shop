package ch.bbw.ss.orderservice.client;

import ch.bbw.ss.orderservice.client.dto.CartResponse;
import ch.bbw.ss.orderservice.service.CartUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Synchronous Feign client for the cart service, resolved via Eureka. */
@FeignClient(name = "cart-service")
public interface CartClient {

    @CircuitBreaker(name = "cart-service-cb", fallbackMethod = "getCartFallback")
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
        throw new CartUnavailableException("Cart is currently unavailable, please try again later", cause);
    }
}
