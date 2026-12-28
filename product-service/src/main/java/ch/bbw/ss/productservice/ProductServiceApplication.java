package ch.bbw.ss.productservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the product catalog service.
 *
 * <p>Acceptance criterion 1: the module exists, the service starts and registers with Eureka.
 * Tests: {@code ProductServiceRegistrationTest#shouldRegisterWithEurekaWhenServiceStarts}.
 */
@SpringBootApplication
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
