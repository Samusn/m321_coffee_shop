package ch.bbw.ss.orderservice.web.dto;

import ch.bbw.ss.orderservice.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

/**
 * @param status the requested new status
 */
public record UpdateStatusRequest(@NotNull OrderStatus status) {
}
