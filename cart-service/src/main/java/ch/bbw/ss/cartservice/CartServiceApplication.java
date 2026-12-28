package ch.bbw.ss.cartservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point of the cart service.
 *
 * <p>Acceptance criterion 1: the module starts and registers with Eureka.
 *
 * <p>Tests: {@code CartIntegrationTest} (context starts with a Redis Testcontainer).
 * The Eureka registration is checked manually on the Eureka dashboard.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class CartServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CartServiceApplication.class, args);
    }
}
