package ch.bbw.ss.orderservice.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrderStatusTest {

    @ParameterizedTest
    @CsvSource({
            "NEU, BESTAETIGT",
            "NEU, ABGELEHNT",
            "BESTAETIGT, IN_ZUBEREITUNG",
            "IN_ZUBEREITUNG, ABGESCHLOSSEN"
    })
    void shouldAllowTransitionWhenTransitionIsValid(OrderStatus current, OrderStatus target) {
        // Given: current and target status from the source

        // When
        boolean allowed = current.canTransitionTo(target);

        // Then
        assertThat(allowed).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "NEU, IN_ZUBEREITUNG",
            "NEU, ABGESCHLOSSEN",
            "BESTAETIGT, ABGELEHNT",
            "BESTAETIGT, NEU",
            "ABGELEHNT, IN_ZUBEREITUNG",
            "IN_ZUBEREITUNG, BESTAETIGT",
            "ABGESCHLOSSEN, NEU",
            "NEU, NEU",
            "BESTAETIGT, BESTAETIGT",
            "ABGESCHLOSSEN, ABGESCHLOSSEN"
    })
    void shouldRejectTransitionWhenTransitionIsInvalid(OrderStatus current, OrderStatus target) {
        // Given: current and target status from the source

        // When
        boolean allowed = current.canTransitionTo(target);

        // Then
        assertThat(allowed).isFalse();
    }

    @Test
    void shouldRejectTransitionWhenTargetIsNull() {
        // Given
        OrderStatus current = OrderStatus.NEU;

        // When
        boolean allowed = current.canTransitionTo(null);

        // Then
        assertThat(allowed).isFalse();
    }
}
