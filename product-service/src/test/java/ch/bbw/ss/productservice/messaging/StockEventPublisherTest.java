package ch.bbw.ss.productservice.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.bbw.ss.productservice.config.KafkaTopicProperties;
import ch.bbw.ss.productservice.event.StockRejectedEvent;
import ch.bbw.ss.productservice.event.StockReservedEvent;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * Tests for issue #12, acceptance criterion 2: producers for {@code stock-reserved} and
 * {@code stock-rejected} in the product service.
 */
@ExtendWith(MockitoExtension.class)
class StockEventPublisherTest {

    private static final String STOCK_RESERVED_TOPIC = "stock-reserved";
    private static final String STOCK_REJECTED_TOPIC = "stock-rejected";
    private static final Long ORDER_ID = 42L;
    private static final String CUSTOMER_ID = "customer-1";

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    private StockEventPublisher stockEventPublisher;

    private final ArgumentCaptor<String> topic = ArgumentCaptor.forClass(String.class);
    private final ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
    private final ArgumentCaptor<Object> payload = ArgumentCaptor.forClass(Object.class);

    @BeforeEach
    void setUp() {
        KafkaTopicProperties topics = new KafkaTopicProperties("order-created", STOCK_RESERVED_TOPIC, STOCK_REJECTED_TOPIC);
        stockEventPublisher = new StockEventPublisher(kafkaTemplate, topics);
    }

    @Test
    void shouldSendStockReservedEventWithOrderIdAsKeyWhenReservationSucceeded() {
        // Given
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(new CompletableFuture<>());

        // When
        stockEventPublisher.publishReserved(ORDER_ID, CUSTOMER_ID);

        // Then
        verify(kafkaTemplate).send(topic.capture(), key.capture(), payload.capture());
        assertThat(topic.getValue()).isEqualTo(STOCK_RESERVED_TOPIC);
        assertThat(key.getValue()).isEqualTo(String.valueOf(ORDER_ID));
        assertThat(payload.getValue()).isEqualTo(new StockReservedEvent(ORDER_ID, CUSTOMER_ID));
    }

    @Test
    void shouldSendStockRejectedEventWithOrderIdAsKeyWhenReservationFailed() {
        // Given
        String reason = "insufficient stock";
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(new CompletableFuture<>());

        // When
        stockEventPublisher.publishRejected(ORDER_ID, reason);

        // Then
        verify(kafkaTemplate).send(topic.capture(), key.capture(), payload.capture());
        assertThat(topic.getValue()).isEqualTo(STOCK_REJECTED_TOPIC);
        assertThat(key.getValue()).isEqualTo(String.valueOf(ORDER_ID));
        assertThat(payload.getValue()).isEqualTo(new StockRejectedEvent(ORDER_ID, reason));
    }
}
