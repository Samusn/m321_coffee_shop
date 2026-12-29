package ch.bbw.ss.orderservice.domain;

/**
 * Lifecycle status of an order. The constant names are German as defined in
 * docs/architektur.md (exception to the English naming rule).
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
     * <p>Acceptance criterion 2a: allowed transitions are NEU to BESTAETIGT or
     * ABGELEHNT, BESTAETIGT to IN_ZUBEREITUNG and IN_ZUBEREITUNG to ABGESCHLOSSEN.
     *
     * <p>Tests: {@code OrderStatusTest.shouldAllowTransitionWhenTransitionIsValid},
     * {@code OrderStatusTest.shouldRejectTransitionWhenTransitionIsInvalid}
     *
     * @param target the requested new status
     * @return true if the transition is allowed
     */
    public boolean canTransitionTo(OrderStatus target) {
        // TODO: Return true when this status is NEU and target is BESTAETIGT or ABGELEHNT.
        // TODO: Return true when this status is BESTAETIGT and target is IN_ZUBEREITUNG.
        // TODO: Return true when this status is IN_ZUBEREITUNG and target is ABGESCHLOSSEN.
        // TODO: Return false when target is the same status as this status.
        // TODO: Return false when target is null.
        // TODO: Return false for every other combination.
        throw new UnsupportedOperationException("TODO");
    }
}
