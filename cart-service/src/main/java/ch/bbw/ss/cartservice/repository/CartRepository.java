package ch.bbw.ss.cartservice.repository;

import ch.bbw.ss.cartservice.domain.Cart;
import org.springframework.data.repository.CrudRepository;

/** Redis repository for carts, keyed by customer ID. */
public interface CartRepository extends CrudRepository<Cart, String> {}
