package ch.bbw.ss.cartservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import ch.bbw.ss.cartservice.domain.Cart;
import ch.bbw.ss.cartservice.domain.CartItem;
import ch.bbw.ss.cartservice.repository.CartRepository;
import ch.bbw.ss.cartservice.service.CartService;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "eureka.client.enabled=false")
@EmbeddedKafka(partitions = 1,
        topics = {"stock-reserved"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class CartIntegrationTest {

    private static final String CUSTOMER_ID = "customer-1";
    private static final String REDIS_KEY = "carts:" + CUSTOMER_ID;
    private static final long SEVEN_DAYS_IN_SECONDS = Duration.ofDays(7).toSeconds();

    private static final String PRODUCT_JSON = """
            {"id": 1, "name": "Espresso", "description": null, "price": 3.50, "stock": 10}
            """;

    private static final HttpServer PRODUCT_SERVICE_STUB = startProductServiceStub();

    @Container
    @ServiceConnection(name = "redis")
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @LocalServerPort
    private int port;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private RestClient client;

    @DynamicPropertySource
    static void registerProductServiceInstance(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.discovery.client.simple.instances.product-service[0].uri",
                () -> "http://localhost:" + PRODUCT_SERVICE_STUB.getAddress().getPort());
    }

    @AfterAll
    static void stopProductServiceStub() {
        PRODUCT_SERVICE_STUB.stop(0);
    }

    @BeforeEach
    void setUp() {
        cartRepository.deleteAll();
        client = RestClient.create("http://localhost:" + port);
    }

    @Test
    void shouldIgnorePriceOfClientWhenItemIsAddedViaRest() {
        // Given: the client sends a manipulated price
        String body = """
                {"productId": 1, "quantity": 2, "unitPrice": 0.01}
                """;

        // When
        ResponseEntity<Void> response = client.post()
                .uri("/api/carts/{customerId}/items", CUSTOMER_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toBodilessEntity();

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Optional<Cart> storedCart = cartRepository.findById(CUSTOMER_ID);
        assertThat(storedCart).isPresent();
        assertThat(storedCart.get().getItems())
                .extracting(CartItem::getProductId, CartItem::getQuantity)
                .containsExactly(tuple(1L, 2));
        assertThat(storedCart.get().getItems().getFirst().getUnitPrice()).isEqualByComparingTo("3.50");
    }

    @Test
    void shouldRemoveCartWhenClearCartIsCalled() {
        // Given
        Cart cart = new Cart(CUSTOMER_ID);
        cart.getItems().add(new CartItem(1L, 2, new BigDecimal("3.50")));
        cartRepository.save(cart);

        // When
        cartService.clearCart(CUSTOMER_ID);

        // Then
        assertThat(cartRepository.findById(CUSTOMER_ID)).isEmpty();
    }

    @Test
    void shouldSetExpiryWhenCartIsSaved() {
        // Given: the product service stub returns the product

        // When
        cartService.addItem(CUSTOMER_ID, 1L, 2);

        // Then
        Long expiryInSeconds = redisTemplate.getExpire(REDIS_KEY);
        assertThat(expiryInSeconds).isPositive().isLessThanOrEqualTo(SEVEN_DAYS_IN_SECONDS);
    }

    @Test
    void shouldExposeCartEndpointsWhenApiDocsIsRequested() {
        // Given
        String apiDocsPath = "/v3/api-docs";

        // When
        ResponseEntity<String> response = client.get()
                .uri(apiDocsPath)
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toEntity(String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("/api/carts/{customerId}")
                .contains("/api/carts/{customerId}/items")
                .contains("/api/carts/{customerId}/items/{productId}");
    }

    private static HttpServer startProductServiceStub() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/api/products/1", exchange -> {
                byte[] body = PRODUCT_JSON.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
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
