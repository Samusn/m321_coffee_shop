package ch.bbw.ss.orderservice.domain;

/**
 * Lifecycle status of an order
 */
public enum OrderStatus {
    NEU,
    BESTAETIGT,
    ABGELEHNT,
    IN_ZUBEREITUNG,
    ABGESCHLOSSEN;

    /**
     * Checks whether this status may change to the given target status.
     *
     * @param target the requested new status
     * @return true if the transition is allowed
     */
    public boolean canTransitionTo(OrderStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case NEU -> target == BESTAETIGT || target == ABGELEHNT;
            case BESTAETIGT -> target == IN_ZUBEREITUNG;
            case IN_ZUBEREITUNG -> target == ABGESCHLOSSEN;
            default -> false;
        };
    }
}
