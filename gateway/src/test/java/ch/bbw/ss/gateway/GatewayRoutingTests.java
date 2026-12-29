package ch.bbw.ss.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "eureka.client.enabled=false")
class GatewayRoutingTests {

    private static final String MOCK_TOKEN = "mock-token";

    private static final List<String> SERVICE_NAMES =
            List.of("product-service", "cart-service", "order-service", "customer-service");

    private static final List<HttpServer> STUBS = SERVICE_NAMES.stream()
            .map(GatewayRoutingTests::startStub)
            .toList();

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void setUpJwt() {
        Jwt jwt = Jwt.withTokenValue(MOCK_TOKEN)
                .header("alg", "RS256")
                .claim("sub", "test-user")
                .claim("realm_access", Map.of("roles", List.of("customer", "staff")))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
        when(jwtDecoder.decode(anyString())).thenReturn(jwt);
    }

    @DynamicPropertySource
    static void registerServiceInstances(DynamicPropertyRegistry registry) {
        for (int i = 0; i < SERVICE_NAMES.size(); i++) {
            int stubPort = STUBS.get(i).getAddress().getPort();
            registry.add("spring.cloud.discovery.client.simple.instances." + SERVICE_NAMES.get(i) + "[0].uri",
                    () -> "http://localhost:" + stubPort);
        }
    }

    @AfterAll
    static void stopStubs() {
        STUBS.forEach(stub -> stub.stop(0));
    }

    @ParameterizedTest
    @CsvSource({
            "/api/products, product-service",
            "/api/products/1, product-service"
    })
    void shouldForwardToProductServiceWithoutToken(String path, String expectedService) {
        // Given
        URI uri = URI.create("http://localhost:" + port + path);

        // When
        HttpResponse<String> response = get(uri);

        // Then
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo(expectedService + " " + path);
    }

    @ParameterizedTest
    @CsvSource({
            "/api/carts/42/items, cart-service",
            "/api/orders/7, order-service",
            "/api/customers/3, customer-service"
    })
    void shouldForwardToMatchingServiceWhenTokenIsValid(String path, String expectedService) {
        // Given
        URI uri = URI.create("http://localhost:" + port + path);

        // When
        HttpResponse<String> response = getWithToken(uri);

        // Then
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo(expectedService + " " + path);
    }

    @Test
    void shouldReturnNotFoundWhenNoRouteMatches() {
        // Given
        URI uri = URI.create("http://localhost:" + port + "/api/unknown");

        // When
        HttpResponse<String> response = getWithToken(uri);

        // Then
        assertThat(response.statusCode()).isEqualTo(404);
    }

    private static HttpResponse<String> get(URI uri) {
        try {
            return HTTP_CLIENT.send(HttpRequest.newBuilder(uri).GET().build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static HttpResponse<String> getWithToken(URI uri) {
        try {
            return HTTP_CLIENT.send(
                    HttpRequest.newBuilder(uri).GET()
                            .header("Authorization", "Bearer " + MOCK_TOKEN)
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static HttpServer startStub(String serviceName) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/", exchange -> {
                byte[] body = (serviceName + " " + exchange.getRequestURI().getPath())
                        .getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, body.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(body);
                }
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
