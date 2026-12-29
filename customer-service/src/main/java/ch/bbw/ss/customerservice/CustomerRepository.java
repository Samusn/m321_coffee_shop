package ch.bbw.ss.customerservice;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Database access for customers.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);

    boolean existsByKeycloakUserId(String keycloakUserId);

    boolean existsByEmailAndIdNot(String email, Long id);
}
