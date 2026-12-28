package ch.bbw.ss.gateway;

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
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Tests for issue #6, acceptance criterion 2: the gateway registers with Eureka.
 * Eureka is simulated by a stub that records every request it receives.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "eureka.client.fetch-registry=false")
class GatewayRegistrationTests {

    private static final List<String> RECEIVED_REQUESTS = new CopyOnWriteArrayList<>();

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
    void shouldRegisterWithEurekaWhenGatewayStarts() {
        // Given: the gateway has started against the Eureka stub

        // When / Then
        await().atMost(Duration.ofSeconds(30))
                .untilAsserted(() -> assertThat(RECEIVED_REQUESTS).contains("POST /eureka/apps/GATEWAY"));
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
