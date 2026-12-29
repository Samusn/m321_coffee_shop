package ch.bbw.ss.orderservice.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import ch.bbw.ss.orderservice.TestcontainersConfiguration;
import ch.bbw.ss.orderservice.client.dto.CartItemResponse;
import ch.bbw.ss.orderservice.client.dto.CartResponse;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Acceptance criterion 3: the cart is fetched synchronously via Feign.
 * The cart service is simulated by a stub registered as simple discovery instance.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "eureka.client.enabled=false")
@EmbeddedKafka(partitions = 1,
        topics = {"order-created", "stock-reserved", "stock-rejected"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class CartClientTest {

    private static final String CUSTOMER_ID = "customer-1";

    private static final String CART_JSON = """
            {"customerId": "customer-1",
             "items": [{"productId": 1, "quantity": 2, "unitPrice": 3.50, "lineTotal": 7.00}],
             "total": 7.00}
            """;

    private static final List<String> RECEIVED_PATHS = new CopyOnWriteArrayList<>();

    private static final HttpServer CART_SERVICE_STUB = startCartServiceStub();

    @Autowired
    private CartClient cartClient;

    @DynamicPropertySource
    static void registerCartServiceInstance(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.discovery.client.simple.instances.cart-service[0].uri",
                () -> "http://localhost:" + CART_SERVICE_STUB.getAddress().getPort());
    }

    @AfterAll
    static void stopCartServiceStub() {
        CART_SERVICE_STUB.stop(0);
    }

    @Test
    void shouldReturnCartWhenCartServiceResponds() {
        // Given: the cart service stub returns a cart with one item

        // When
        CartResponse cart = cartClient.getCart(CUSTOMER_ID);

        // Then
        assertThat(RECEIVED_PATHS).containsExactly("/api/carts/" + CUSTOMER_ID);
        assertThat(cart.customerId()).isEqualTo(CUSTOMER_ID);
        assertThat(cart.items())
                .extracting(CartItemResponse::productId, CartItemResponse::quantity)
                .containsExactly(tuple(1L, 2));
        assertThat(cart.items().getFirst().unitPrice()).isEqualByComparingTo("3.50");
        assertThat(cart.total()).isEqualByComparingTo("7.00");
    }

    private static HttpServer startCartServiceStub() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/", exchange -> {
                RECEIVED_PATHS.add(exchange.getRequestURI().getPath());
                byte[] body = CART_JSON.getBytes(StandardCharsets.UTF_8);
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
