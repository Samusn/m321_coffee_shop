package ch.bbw.ss.orderservice;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Acceptance criterion 1: the order service starts and registers with Eureka.
 * Eureka is simulated by a stub that releases a latch when the registration arrives.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "eureka.client.fetch-registry=false")
@EmbeddedKafka(partitions = 1,
        topics = {"order-created", "stock-reserved", "stock-rejected"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class OrderRegistrationTest {

    private static final String REGISTRATION_REQUEST = "POST /eureka/apps/ORDER-SERVICE";

    private static final CountDownLatch REGISTRATION_RECEIVED = new CountDownLatch(1);

    private static final HttpServer EUREKA_STUB = startEurekaStub();

    @DynamicPropertySource
    static void registerEurekaUrl(DynamicPropertyRegistry registry) {
        registry.add("eureka.client.service-url.defaultZone",
                () -> "http://localhost:" + EUREKA_STUB.getAddress().getPort() + "/eureka/");
    }

    @AfterAll
    static void stopEurekaStub() {
        EUREKA_STUB.stop(0);
    }

    @Test
    void shouldRegisterWithEurekaWhenServiceStarts() throws InterruptedException {
        // Given: the order service has started against the Eureka stub

        // When
        boolean registered = REGISTRATION_RECEIVED.await(30, TimeUnit.SECONDS);

        // Then
        assertThat(registered).isTrue();
    }

    private static HttpServer startEurekaStub() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/", exchange -> {
                String request = exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath();
                if (REGISTRATION_REQUEST.equals(request)) {
                    REGISTRATION_RECEIVED.countDown();
                }
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
