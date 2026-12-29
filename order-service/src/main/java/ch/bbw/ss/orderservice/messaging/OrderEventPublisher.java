package ch.bbw.ss.orderservice.messaging;

import ch.bbw.ss.orderservice.config.KafkaTopicProperties;
import ch.bbw.ss.orderservice.domain.Order;
import ch.bbw.ss.orderservice.event.OrderCreatedEvent;
import ch.bbw.ss.orderservice.event.OrderItemEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes order events to Kafka.
 */
@Component
public class OrderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTopicProperties kafkaTopicProperties;

    public OrderEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                               KafkaTopicProperties kafkaTopicProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaTopicProperties = kafkaTopicProperties;
    }

    /**
     * Publishes an {@code OrderCreatedEvent} for the saved order.
     *
     * @param order the saved order with ID
     */
    public void publishOrderCreated(Order order) {
        var items = order.getItems().stream()
                .map(item -> new OrderItemEvent(item.getProductId(), item.getQuantity()))
                .toList();
        var event = new OrderCreatedEvent(order.getId(), order.getCustomerId(), items);
        kafkaTemplate.send(kafkaTopicProperties.orderCreated(), String.valueOf(order.getId()), event);
    }
}
