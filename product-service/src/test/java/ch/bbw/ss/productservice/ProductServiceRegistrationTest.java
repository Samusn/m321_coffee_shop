package ch.bbw.ss.productservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.testcontainers.utility.DockerImageName;

/**
 * Tests for issue #9, acceptance criterion 1: the product-service starts and registers with Eureka.
 * Eureka is simulated by a stub that records every request it receives.
 */
@Testcontainers
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "eureka.client.fetch-registry=false")
@EmbeddedKafka(partitions = 1,
        topics = {"order-created", "stock-reserved", "stock-rejected"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class ProductServiceRegistrationTest {

    private static final List<String> RECEIVED_REQUESTS = new CopyOnWriteArrayList<>();

    private static final HttpServer EUREKA_STUB = startEurekaStub();

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:17"));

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
    void shouldRegisterWithEurekaWhenServiceStarts() {
        // Given: the product-service has started against the Eureka stub

        // When / Then
        await().atMost(Duration.ofSeconds(30))
                .untilAsserted(() -> assertThat(RECEIVED_REQUESTS).contains("POST /eureka/apps/PRODUCT-SERVICE"));
    }

    private static HttpServer startEurekaStub() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/", exchange -> {
                RECEIVED_REQUESTS.add(exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath());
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
