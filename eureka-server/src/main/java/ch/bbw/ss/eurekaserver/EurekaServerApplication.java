package ch.bbw.ss.eurekaserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Service registry where all coffee shop services and the gateway register.
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    /**
     * Starts the Eureka server.
     * Acceptance criteria 2 and 3 of issue #5.
     * Tests: EurekaServerApplicationTests#contextLoads,
     * EurekaServerApplicationTests#shouldReturnDashboardWhenRootIsRequested.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
