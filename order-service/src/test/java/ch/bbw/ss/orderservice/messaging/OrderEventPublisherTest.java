package ch.bbw.ss.orderservice.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ch.bbw.ss.orderservice.config.KafkaTopicProperties;
import ch.bbw.ss.orderservice.domain.Order;
import ch.bbw.ss.orderservice.event.OrderCreatedEvent;
import ch.bbw.ss.orderservice.event.OrderItemEvent;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Tests for issue #12, acceptance criterion 2: producer for {@code order-created} in the order service.
 */
@ExtendWith(MockitoExtension.class)
class OrderEventPublisherTest {

    private static final String ORDER_CREATED_TOPIC = "order-created";
    private static final String CUSTOMER_ID = "customer-1";
    private static final Long ORDER_ID = 42L;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    private OrderEventPublisher orderEventPublisher;

    @BeforeEach
    void setUp() {
        KafkaTopicProperties topics = new KafkaTopicProperties(ORDER_CREATED_TOPIC, "stock-reserved", "stock-rejected");
        orderEventPublisher = new OrderEventPublisher(kafkaTemplate, topics);
    }

    @Test
    void shouldSendOrderCreatedEventWithOrderIdAsKeyWhenOrderIsPublished() {
        // Given
        Order order = new Order(CUSTOMER_ID);
        order.addItem(1L, 2, new BigDecimal("3.50"));
        order.addItem(2L, 1, new BigDecimal("4.20"));
        ReflectionTestUtils.setField(order, "id", ORDER_ID);
        when(kafkaTemplate.send(anyString(), anyString(), any())).thenReturn(new CompletableFuture<>());
        ArgumentCaptor<String> topic = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> key = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> payload = ArgumentCaptor.forClass(Object.class);

        // When
        orderEventPublisher.publishOrderCreated(order);

        // Then
        verify(kafkaTemplate).send(topic.capture(), key.capture(), payload.capture());
        assertThat(topic.getValue()).isEqualTo(ORDER_CREATED_TOPIC);
        assertThat(key.getValue()).isEqualTo(String.valueOf(ORDER_ID));
        assertThat(payload.getValue()).isEqualTo(new OrderCreatedEvent(ORDER_ID, CUSTOMER_ID, List.of(
                new OrderItemEvent(1L, 2),
                new OrderItemEvent(2L, 1))));
    }
}
