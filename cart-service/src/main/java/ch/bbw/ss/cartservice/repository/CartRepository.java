package ch.bbw.ss.cartservice.repository;

import ch.bbw.ss.cartservice.domain.Cart;
import org.springframework.data.repository.CrudRepository;

/**
 * Redis repository for carts, keyed by customer ID.
 *
 * <p>Acceptance criterion 4: the own database (Redis) is connected.
 *
 * <p>Tests: {@code CartIntegrationTest#shouldPersistItemWhenAddedViaRest},
 * {@code CartIntegrationTest#shouldRemoveCartWhenClearCartIsCalled}.
 */
public interface CartRepository extends CrudRepository<Cart, String> {
}
