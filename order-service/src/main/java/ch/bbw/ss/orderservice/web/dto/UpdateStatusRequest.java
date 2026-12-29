package ch.bbw.ss.orderservice.web.dto;

import ch.bbw.ss.orderservice.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request body to change the status of an order.
 *
 * <p>Acceptance criterion 2b: a missing status returns 400.
 *
 * <p>Tests: {@code OrderControllerTest.shouldReturnBadRequestWhenStatusIsMissing}
 *
 * @param status the requested new status
 */
public record UpdateStatusRequest(@NotNull OrderStatus status) {
}
