package ch.bbw.ss.orderservice.web;

import ch.bbw.ss.orderservice.service.OrderService;
import ch.bbw.ss.orderservice.web.dto.CreateOrderRequest;
import ch.bbw.ss.orderservice.web.dto.OrderResponse;
import ch.bbw.ss.orderservice.web.dto.UpdateStatusRequest;
import io.swagger.v3.oas.annotations.Operation;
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
 * REST endpoints of the order service.
 *
 * <p>Acceptance criterion 2, 5, 6: endpoints reachable via REST and the gateway,
 * documented with Swagger.
 *
 * <p>Tests: {@code OrderIntegrationTest.shouldExposeOrderEndpointsWhenApiDocsIsRequested},
 * {@code GatewayRoutingTests.shouldForwardToMatchingServiceWhenPathMatchesRoute}
 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Order", description = "Place orders and manage their status")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Places an order from the cart of the customer.
     *
     * <p>Acceptance criterion 2, 2b, 4: responds with 201 and Location header,
     * blank customerId or empty cart responds with 400.
     *
     * <p>Tests: {@code OrderControllerTest.shouldReturnCreatedWhenOrderIsPlaced},
     * {@code OrderControllerTest.shouldReturnBadRequestWhenCustomerIdIsBlank},
     * {@code OrderControllerTest.shouldReturnBadRequestWhenCartIsEmpty},
     * {@code OrderIntegrationTest.shouldPersistOrderWithItemsWhenPostedViaRest}
     */
    @PostMapping
    @Operation(summary = "Place order", description = "Creates an order from the cart of the customer")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        // TODO: Create the order for customerId of request via orderService.
        // TODO: Respond with 201, a Location header pointing to the new order id and the OrderResponse as body.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Returns an order by its ID.
     *
     * <p>Acceptance criterion 2, 2b: responds with 200, unknown ID responds with 404.
     *
     * <p>Tests: {@code OrderControllerTest.shouldReturnOrderWhenGetIsCalled},
     * {@code OrderControllerTest.shouldReturnNotFoundWhenOrderDoesNotExist}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get order", description = "Returns the order with the given ID")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        // TODO: Load the order with id via orderService and respond with 200 and the OrderResponse.
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Changes the status of an order.
     *
     * <p>Acceptance criterion 2a, 2b: responds with 200, invalid transition responds with 409,
     * missing status responds with 400.
     *
     * <p>Tests: {@code OrderControllerTest.shouldReturnOkWhenStatusTransitionIsValid},
     * {@code OrderControllerTest.shouldReturnConflictWhenStatusTransitionIsInvalid},
     * {@code OrderControllerTest.shouldReturnBadRequestWhenStatusIsMissing}
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "Update status", description = "Changes the status of the order if the transition is allowed")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id,
                                                      @Valid @RequestBody UpdateStatusRequest request) {
        // TODO: Update the status of the order with id to status of request via orderService.
        // TODO: Respond with 200 and the OrderResponse of the updated order.
        throw new UnsupportedOperationException("TODO");
    }
}
