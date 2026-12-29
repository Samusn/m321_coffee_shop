package ch.bbw.ss.orderservice.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * @param customerId ID of the customer whose cart is ordered
 */
public record CreateOrderRequest(@NotBlank String customerId) {
}
