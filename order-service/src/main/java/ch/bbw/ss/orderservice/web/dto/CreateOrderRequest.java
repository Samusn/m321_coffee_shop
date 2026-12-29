package ch.bbw.ss.orderservice.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request body to place an order.
 *
 * <p>Acceptance criterion 2b: a blank customerId returns 400.
 *
 * <p>Tests: {@code OrderControllerTest.shouldReturnBadRequestWhenCustomerIdIsBlank}
 *
 * @param customerId ID of the customer whose cart is ordered
 */
public record CreateOrderRequest(@NotBlank String customerId) {
}
