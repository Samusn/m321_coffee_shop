package ch.bbw.ss.orderservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Kafka topic names, bound from the {@code kafka.topics} prefix in {@code application.yml}.
 *
 * @param orderCreated  topic the order service publishes new orders to
 * @param stockReserved topic with successful stock reservations
 * @param stockRejected topic with rejected stock reservations
 */
@ConfigurationProperties("kafka.topics")
public record KafkaTopicProperties(String orderCreated, String stockReserved, String stockRejected) {}
