package ch.bbw.ss.orderservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.when;

import ch.bbw.ss.orderservice.client.CartClient;
import ch.bbw.ss.orderservice.client.dto.CartItemResponse;
import ch.bbw.ss.orderservice.client.dto.CartResponse;
import ch.bbw.ss.orderservice.config.KafkaTopicProperties;
import ch.bbw.ss.orderservice.domain.OrderStatus;
import ch.bbw.ss.orderservice.event.StockReservedEvent;
import ch.bbw.ss.orderservice.repository.OrderRepository;
import ch.bbw.ss.orderservice.service.OrderService;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "eureka.client.enabled=false")
@EmbeddedKafka(partitions = 1,
        topics = {"order-created", "stock-reserved", "stock-rejected"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class OrderKafkaIntegrationTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(15);
    private static final String CUSTOMER_ID = "customer-1";

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private KafkaTopicProperties kafkaTopicProperties;

    @MockitoBean
    private CartClient cartClient;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
    }

    @Test
    void shouldPublishOrderCreatedWhenOrderIsPosted() {
        // Given
        CartResponse cart = new CartResponse(CUSTOMER_ID, List.of(
                new CartItemResponse(1L, 2, new BigDecimal("3.50"), new BigDecimal("7.00"))),
                new BigDecimal("7.00"));
        when(cartClient.getCart(CUSTOMER_ID)).thenReturn(cart);
        List<ConsumerRecord<String, String>> received = new ArrayList<>();

        try (KafkaConsumer<String, String> consumer = testConsumer("order-created-test")) {
            consumer.subscribe(List.of(kafkaTopicProperties.orderCreated()));

            // When
            var order = orderService.createOrder(CUSTOMER_ID);

            // Then
            await().atMost(TIMEOUT).untilAsserted(() -> {
                consumer.poll(Duration.ofMillis(200)).forEach(received::add);
                assertThat(received)
                        .anySatisfy(record -> {
                            assertThat(record.key()).isEqualTo(String.valueOf(order.getId()));
                            assertThat(record.value()).contains("\"orderId\":" + order.getId());
                            assertThat(record.value()).contains("\"customerId\":\"" + CUSTOMER_ID + "\"");
                        });
            });
        }
    }

    @Test
    void shouldConfirmOrderWhenStockReservedEventIsReceived() {
        // Given
        CartResponse cart = new CartResponse(CUSTOMER_ID, List.of(
                new CartItemResponse(1L, 2, new BigDecimal("3.50"), new BigDecimal("7.00"))),
                new BigDecimal("7.00"));
        when(cartClient.getCart(CUSTOMER_ID)).thenReturn(cart);
        var order = orderService.createOrder(CUSTOMER_ID);

        // When
        var event = new StockReservedEvent(order.getId(), CUSTOMER_ID);
        kafkaTemplate.send(kafkaTopicProperties.stockReserved(), String.valueOf(order.getId()), event);

        // Then
        await().atMost(TIMEOUT).untilAsserted(() ->
                assertThat(orderRepository.findById(order.getId()).orElseThrow().getStatus())
                        .isEqualTo(OrderStatus.BESTAETIGT));
    }

    private KafkaConsumer<String, String> testConsumer(String groupId) {
        return new KafkaConsumer<>(Map.<String, Object>of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ConsumerConfig.GROUP_ID_CONFIG, groupId,
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"),
                new StringDeserializer(), new StringDeserializer());
    }
}
