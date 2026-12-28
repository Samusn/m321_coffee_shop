package ch.bbw.ss.customerservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Service that manages customer data and registers with Eureka.
 */
@SpringBootApplication
public class CustomerServiceApplication {

    /**
     * Starts the customer service.
     * Acceptance criterion 1 of issue #11.
     * Test: CustomerRegistrationTests#shouldRegisterWithEurekaWhenServiceStarts.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }
}
