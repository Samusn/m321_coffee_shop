package ch.bbw.ss.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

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
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "eureka.client.enabled=false")
class GatewaySecurityTests {

    private static final String MOCK_TOKEN = "mock-token";
    private static final List<String> SERVICE_NAMES =
            List.of("product-service", "cart-service", "order-service", "customer-service");

    private static final List<HttpServer> STUBS = SERVICE_NAMES.stream()
            .map(GatewaySecurityTests::startStub)
            .toList();

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @MockitoBean
    private JwtDecoder jwtDecoder;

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

    private void mockJwtWithRoles(String... roles) {
        Jwt jwt = Jwt.withTokenValue(MOCK_TOKEN)
                .header("alg", "RS256")
                .claim("sub", "test-user")
                .claim("realm_access", Map.of("roles", List.of(roles)))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
        when(jwtDecoder.decode(anyString())).thenReturn(jwt);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/carts/1", "/api/orders/1", "/api/customers/1"})
    void shouldReturnUnauthorizedWhenTokenIsMissing(String path) {
        URI uri = URI.create("http://localhost:" + port + path);

        HttpResponse<String> response = get(uri);

        assertThat(response.statusCode()).isEqualTo(401);
    }

    @Test
    void shouldForwardWhenProductsAreReadWithoutToken() {
        URI uri = URI.create("http://localhost:" + port + "/api/products");

        HttpResponse<String> response = get(uri);

        assertThat(response.statusCode()).isEqualTo(200);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/carts/1", "/api/orders/1", "/api/customers/1"})
    void shouldForwardWhenCustomerTokenIsValid(String path) {
        mockJwtWithRoles("customer");
        URI uri = URI.create("http://localhost:" + port + path);

        HttpResponse<String> response = getWithToken(uri);

        assertThat(response.statusCode()).isEqualTo(200);
    }

    @Test
    void shouldReturnForbiddenWhenCustomerCreatesProduct() {
        mockJwtWithRoles("customer");
        URI uri = URI.create("http://localhost:" + port + "/api/products");

        HttpResponse<String> response = sendWithToken(uri, "POST", "{\"name\":\"test\"}");

        assertThat(response.statusCode()).isEqualTo(403);
    }

    @Test
    void shouldReturnForbiddenWhenCustomerSetsOrderStatus() {
        mockJwtWithRoles("customer");
        URI uri = URI.create("http://localhost:" + port + "/api/orders/1/status");

        HttpResponse<String> response = sendWithToken(uri, "PUT", "{\"status\":\"BESTAETIGT\"}");

        assertThat(response.statusCode()).isEqualTo(403);
    }

    @Test
    void shouldForwardWhenStaffCreatesProduct() {
        mockJwtWithRoles("staff");
        URI uri = URI.create("http://localhost:" + port + "/api/products");

        HttpResponse<String> response = sendWithToken(uri, "POST", "{\"name\":\"test\"}");

        assertThat(response.statusCode()).isEqualTo(200);
    }

    @Test
    void shouldForwardWhenStaffSetsOrderStatus() {
        mockJwtWithRoles("staff");
        URI uri = URI.create("http://localhost:" + port + "/api/orders/1/status");

        HttpResponse<String> response = sendWithToken(uri, "PUT", "{\"status\":\"BESTAETIGT\"}");

        assertThat(response.statusCode()).isEqualTo(200);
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

    private static HttpResponse<String> sendWithToken(URI uri, String method, String body) {
        try {
            return HTTP_CLIENT.send(
                    HttpRequest.newBuilder(uri)
                            .method(method, HttpRequest.BodyPublishers.ofString(body))
                            .header("Authorization", "Bearer " + MOCK_TOKEN)
                            .header("Content-Type", "application/json")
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
                byte[] responseBody = (serviceName + " " + exchange.getRequestURI().getPath())
                        .getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, responseBody.length);
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(responseBody);
                }
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
