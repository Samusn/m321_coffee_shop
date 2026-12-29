package ch.bbw.ss.orderservice.repository;

import ch.bbw.ss.orderservice.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Persists orders in the order database.
 *
 * <p>Acceptance criterion 4: the own PostgreSQL database is connected.
 *
 * <p>Tests: {@code OrderIntegrationTest.shouldPersistOrderWithItemsWhenPostedViaRest}
 */
public interface OrderRepository extends JpaRepository<Order, Long> {
}
