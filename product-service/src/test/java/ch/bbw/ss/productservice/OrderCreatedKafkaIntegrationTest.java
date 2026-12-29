package ch.bbw.ss.productservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import ch.bbw.ss.productservice.config.KafkaTopicProperties;
import ch.bbw.ss.productservice.domain.Product;
import ch.bbw.ss.productservice.event.OrderCreatedEvent;
import ch.bbw.ss.productservice.event.OrderItemEvent;
import ch.bbw.ss.productservice.repository.ProductRepository;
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
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Tests for issue #12, acceptance criterion 4: an event of the order flow arrives at the receiving service.
 */
@Testcontainers
@SpringBootTest(properties = "eureka.client.enabled=false")
@EmbeddedKafka(partitions = 1,
        topics = {"order-created", "stock-reserved", "stock-rejected"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class OrderCreatedKafkaIntegrationTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(15);
    private static final String CUSTOMER_ID = "customer-1";

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:17"));

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    private KafkaTopicProperties kafkaTopicProperties;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
    }

    @Test
    void shouldReduceStockWhenOrderCreatedEventIsReceived() {
        // Given
        Product espresso = productRepository.save(
                new Product("Espresso", "Strong coffee", new BigDecimal("3.50"), 10));
        Long orderId = 101L;
        OrderCreatedEvent event = new OrderCreatedEvent(orderId, CUSTOMER_ID,
                List.of(new OrderItemEvent(espresso.getId(), 2)));

        // When
        kafkaTemplate.send(kafkaTopicProperties.orderCreated(), String.valueOf(orderId), event);

        // Then
        await().atMost(TIMEOUT).untilAsserted(() ->
                assertThat(productRepository.findById(espresso.getId()).orElseThrow().getStock()).isEqualTo(8));
    }

    @Test
    void shouldPublishStockRejectedWhenStockIsInsufficient() {
        // Given
        Product espresso = productRepository.save(
                new Product("Espresso", "Strong coffee", new BigDecimal("3.50"), 1));
        Long orderId = 102L;
        OrderCreatedEvent event = new OrderCreatedEvent(orderId, CUSTOMER_ID,
                List.of(new OrderItemEvent(espresso.getId(), 5)));
        List<ConsumerRecord<String, String>> received = new ArrayList<>();

        try (KafkaConsumer<String, String> consumer = testConsumer()) {
            consumer.subscribe(List.of(kafkaTopicProperties.stockRejected()));

            // When
            kafkaTemplate.send(kafkaTopicProperties.orderCreated(), String.valueOf(orderId), event);

            // Then
            await().atMost(TIMEOUT).untilAsserted(() -> {
                consumer.poll(Duration.ofMillis(200)).forEach(received::add);
                assertThat(received)
                        .anySatisfy(record -> {
                            assertThat(record.key()).isEqualTo(String.valueOf(orderId));
                            assertThat(record.value()).contains("\"orderId\":" + orderId);
                        });
            });
        }
        assertThat(productRepository.findById(espresso.getId()).orElseThrow().getStock()).isEqualTo(1);
    }

    private KafkaConsumer<String, String> testConsumer() {
        return new KafkaConsumer<>(Map.<String, Object>of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                ConsumerConfig.GROUP_ID_CONFIG, "stock-rejected-test",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"),
                new StringDeserializer(), new StringDeserializer());
    }
}
