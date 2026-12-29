package ch.bbw.ss.orderservice.repository;

import ch.bbw.ss.orderservice.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

/** Persists orders in the order database. */
public interface OrderRepository extends JpaRepository<Order, Long> {
}
