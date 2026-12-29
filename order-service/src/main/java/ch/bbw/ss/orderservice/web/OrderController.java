package ch.bbw.ss.orderservice.web;

import ch.bbw.ss.orderservice.domain.Order;
import ch.bbw.ss.orderservice.service.OrderService;
import ch.bbw.ss.orderservice.web.dto.CreateOrderRequest;
import ch.bbw.ss.orderservice.web.dto.OrderResponse;
import ch.bbw.ss.orderservice.web.dto.UpdateStatusRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** REST endpoints of the order service. */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Order", description = "Place orders and manage their status")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Places an order from the cart of the customer. */
    @PostMapping
    @Operation(summary = "Place order", description = "Creates an order from the cart of the customer")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Order order = orderService.createOrder(request.customerId());
        OrderResponse response = OrderResponse.from(order);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    /** Returns an order by its ID. */
    @GetMapping("/{id}")
    @Operation(summary = "Get order", description = "Returns the order with the given ID")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(OrderResponse.from(orderService.getOrder(id)));
    }

    /** Changes the status of an order. */
    @PutMapping("/{id}/status")
    @Operation(summary = "Update status", description = "Changes the status of the order if the transition is allowed")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id,
                                                      @Valid @RequestBody UpdateStatusRequest request) {
        Order order = orderService.updateStatus(id, request.status());
        return ResponseEntity.ok(OrderResponse.from(order));
    }
}
