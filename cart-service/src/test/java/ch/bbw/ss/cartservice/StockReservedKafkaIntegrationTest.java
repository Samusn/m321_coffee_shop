package ch.bbw.ss.cartservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import ch.bbw.ss.cartservice.domain.Cart;
import ch.bbw.ss.cartservice.domain.CartItem;
import ch.bbw.ss.cartservice.repository.CartRepository;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(properties = "eureka.client.enabled=false")
@EmbeddedKafka(partitions = 1,
        topics = {"stock-reserved"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class StockReservedKafkaIntegrationTest {

    private static final Duration TIMEOUT = Duration.ofSeconds(15);
    private static final String CUSTOMER_ID = "customer-1";

    @Container
    @ServiceConnection(name = "redis")
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @Autowired
    private CartRepository cartRepository;

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @BeforeEach
    void setUp() {
        cartRepository.deleteAll();
    }

    @Test
    void shouldClearCartWhenStockReservedEventIsReceived() {
        // Given
        Cart cart = new Cart(CUSTOMER_ID);
        cart.addItem(1L, 2, new BigDecimal("3.50"));
        cartRepository.save(cart);
        assertThat(cartRepository.findById(CUSTOMER_ID)).isPresent();

        // When
        String json = "{\"orderId\":42,\"customerId\":\"" + CUSTOMER_ID + "\"}";
        try (var producer = new KafkaProducer<String, String>(Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers),
                new StringSerializer(), new StringSerializer())) {
            producer.send(new ProducerRecord<>("stock-reserved", "42", json));
            producer.flush();
        }

        // Then
        await().atMost(TIMEOUT).untilAsserted(() ->
                assertThat(cartRepository.findById(CUSTOMER_ID)).isEmpty());
    }
}
