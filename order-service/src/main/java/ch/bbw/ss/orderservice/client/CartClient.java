package ch.bbw.ss.orderservice.client;

import ch.bbw.ss.orderservice.client.dto.CartResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Synchronous Feign client for the cart service, resolved via Eureka. */
@FeignClient(name = "cart-service")
public interface CartClient {

    @GetMapping("/api/carts/{customerId}")
    CartResponse getCart(@PathVariable String customerId);
}
