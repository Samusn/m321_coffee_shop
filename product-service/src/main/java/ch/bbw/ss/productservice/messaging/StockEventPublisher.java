package ch.bbw.ss.productservice.messaging;

import ch.bbw.ss.productservice.config.KafkaTopicProperties;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes the result of a stock reservation to Kafka.
 */
@Component
public class StockEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTopicProperties kafkaTopicProperties;

    public StockEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                               KafkaTopicProperties kafkaTopicProperties) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaTopicProperties = kafkaTopicProperties;
    }

    /**
     * Publishes a {@code StockReservedEvent}.
     *
     * @param orderId    ID of the order
     * @param customerId ID of the customer
     */
    public void publishReserved(Long orderId, String customerId) {
        var event = new ch.bbw.ss.productservice.event.StockReservedEvent(orderId, customerId);
        kafkaTemplate.send(kafkaTopicProperties.stockReserved(), String.valueOf(orderId), event);
    }

    /**
     * Publishes a {@code StockRejectedEvent}.
     *
     * @param orderId ID of the order
     * @param reason  reason of the rejection
     */
    public void publishRejected(Long orderId, String reason) {
        var event = new ch.bbw.ss.productservice.event.StockRejectedEvent(orderId, reason);
        kafkaTemplate.send(kafkaTopicProperties.stockRejected(), String.valueOf(orderId), event);
    }
}
