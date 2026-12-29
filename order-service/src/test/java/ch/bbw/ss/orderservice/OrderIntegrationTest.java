package ch.bbw.ss.orderservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.when;

import ch.bbw.ss.orderservice.client.CartClient;
import ch.bbw.ss.orderservice.client.dto.CartItemResponse;
import ch.bbw.ss.orderservice.client.dto.CartResponse;
import ch.bbw.ss.orderservice.domain.Order;
import ch.bbw.ss.orderservice.domain.OrderItem;
import ch.bbw.ss.orderservice.domain.OrderStatus;
import ch.bbw.ss.orderservice.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.web.client.RestClient;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "eureka.client.enabled=false")
@EmbeddedKafka(partitions = 1,
        topics = {"order-created", "stock-reserved", "stock-rejected"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class OrderIntegrationTest {

    private static final String CUSTOMER_ID = "customer-1";

    @LocalServerPort
    private int port;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @MockitoBean
    private CartClient cartClient;

    private RestClient client;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        client = RestClient.create("http://localhost:" + port);
    }

    @Test
    void shouldPersistOrderWithItemsWhenPostedViaRest() {
        // Given
        CartResponse cart = new CartResponse(CUSTOMER_ID, List.of(
                new CartItemResponse(1L, 2, new BigDecimal("3.50"), new BigDecimal("7.00"))),
                new BigDecimal("7.00"));
        when(cartClient.getCart(CUSTOMER_ID)).thenReturn(cart);
        String body = """
                {"customerId": "customer-1"}
                """;

        // When
        ResponseEntity<String> response = client.post()
                .uri("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toEntity(String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        new TransactionTemplate(transactionManager).executeWithoutResult(transaction -> {
            List<Order> storedOrders = orderRepository.findAll();
            assertThat(storedOrders).hasSize(1);
            Order storedOrder = storedOrders.getFirst();
            assertThat(storedOrder.getCustomerId()).isEqualTo(CUSTOMER_ID);
            assertThat(storedOrder.getStatus()).isEqualTo(OrderStatus.NEU);
            assertThat(storedOrder.getItems())
                    .extracting(OrderItem::getProductId, OrderItem::getQuantity)
                    .containsExactly(tuple(1L, 2));
            assertThat(storedOrder.getItems().getFirst().getUnitPrice()).isEqualByComparingTo("3.50");
            assertThat(response.getHeaders().getLocation()).hasPath("/api/orders/" + storedOrder.getId());
        });
    }

    @Test
    void shouldExposeOrderEndpointsWhenApiDocsIsRequested() {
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
                .contains("\"/api/orders\"")
                .contains("/api/orders/{id}")
                .contains("/api/orders/{id}/status")
                .contains("\"Order\"");
    }
}
