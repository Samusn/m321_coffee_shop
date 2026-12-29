package ch.bbw.ss.orderservice;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.serverError;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

import ch.bbw.ss.orderservice.client.CartClient;
import ch.bbw.ss.orderservice.repository.OrderRepository;
import ch.bbw.ss.orderservice.service.CartUnavailableException;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.web.client.RestClient;

/** Failure cases of the cart service, simulated with WireMock and called through the real Feign client. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "eureka.client.enabled=false")
@EmbeddedKafka(partitions = 1,
        topics = {"order-created", "stock-reserved", "stock-rejected"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class CartServiceFailureTest {

    private static final String CUSTOMER_ID = "customer-1";
    private static final String CART_PATH = "/api/carts/" + CUSTOMER_ID;
    private static final String CIRCUIT_BREAKER_NAME = "cart-service-cb";
    private static final int CALLS_UNTIL_OPEN = 3;

    private static final String CART_JSON = """
            {"customerId": "customer-1",
             "items": [{"productId": 1, "quantity": 2, "unitPrice": 3.50, "lineTotal": 7.00}],
             "total": 7.00}
            """;

    private static final WireMockServer CART_SERVICE = startCartService();

    @LocalServerPort
    private int port;

    @Autowired
    private CartClient cartClient;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @DynamicPropertySource
    static void registerCartServiceInstance(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.discovery.client.simple.instances.cart-service[0].uri", CART_SERVICE::baseUrl);
    }

    @BeforeEach
    void setUp() {
        CART_SERVICE.resetAll();
        circuitBreaker().reset();
        orderRepository.deleteAll();
    }

    @AfterAll
    static void stopCartService() {
        CART_SERVICE.stop();
    }

    @Test
    void shouldThrowCartUnavailableExceptionWhenCartServiceFails() {
        // Given
        CART_SERVICE.stubFor(get(urlEqualTo(CART_PATH)).willReturn(serverError()));

        // When / Then
        assertThatThrownBy(() -> cartClient.getCart(CUSTOMER_ID))
                .isInstanceOf(CartUnavailableException.class)
                .hasCauseInstanceOf(Exception.class);
    }

    @Test
    void shouldThrowCartUnavailableExceptionWhenCartServiceIsTooSlow() {
        // Given
        CART_SERVICE.stubFor(get(urlEqualTo(CART_PATH)).willReturn(okJson(CART_JSON).withFixedDelay(3000)));
        Instant start = Instant.now();

        // When
        Throwable thrown = catchThrowable(() -> cartClient.getCart(CUSTOMER_ID));

        // Then
        Duration elapsed = Duration.between(start, Instant.now());
        assertThat(thrown).isInstanceOf(CartUnavailableException.class);
        assertThat(elapsed).isLessThan(Duration.ofMillis(2500));
    }

    @Test
    void shouldStopCallingCartServiceWhenCircuitBreakerIsOpen() {
        // Given
        CART_SERVICE.stubFor(get(urlEqualTo(CART_PATH)).willReturn(serverError()));
        for (int call = 0; call < CALLS_UNTIL_OPEN; call++) {
            catchThrowable(() -> cartClient.getCart(CUSTOMER_ID));
        }

        // When
        Throwable thrown = catchThrowable(() -> cartClient.getCart(CUSTOMER_ID));

        // Then
        assertThat(circuitBreaker().getState()).isEqualTo(CircuitBreaker.State.OPEN);
        assertThat(thrown).isInstanceOf(CartUnavailableException.class);
        CART_SERVICE.verify(CALLS_UNTIL_OPEN, getRequestedFor(urlEqualTo(CART_PATH)));
    }

    @Test
    void shouldReturnServiceUnavailableWithoutSavingOrderWhenCartServiceFails() {
        // Given
        CART_SERVICE.stubFor(get(urlEqualTo(CART_PATH)).willReturn(serverError()));
        String body = """
                {"customerId": "customer-1"}
                """;

        // When
        ResponseEntity<String> response = RestClient.create("http://localhost:" + port).post()
                .uri("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toEntity(String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).contains("\"detail\":\"");
        assertThat(orderRepository.count()).isZero();
    }

    private CircuitBreaker circuitBreaker() {
        return circuitBreakerRegistry.circuitBreaker(CIRCUIT_BREAKER_NAME);
    }

    private static WireMockServer startCartService() {
        WireMockServer server = new WireMockServer(WireMockConfiguration.options().dynamicPort());
        server.start();
        return server;
    }
}
