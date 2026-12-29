package ch.bbw.ss.orderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Entry point of the order service.
 *
 * <p>Acceptance criterion 1: the service starts and registers with Eureka.
 *
 * <p>Tests: {@code OrderRegistrationTest.shouldRegisterWithEurekaWhenServiceStarts}
 */
@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(OrderServiceApplication.class, args);
  }
}
