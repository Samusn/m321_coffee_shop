package ch.bbw.ss.productservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Kafka topic names, bound from the {@code kafka.topics} prefix in {@code application.yml}.
 *
 * @param orderCreated  topic with new orders
 * @param stockReserved topic the product service publishes successful reservations to
 * @param stockRejected topic the product service publishes rejected reservations to
 */
@ConfigurationProperties("kafka.topics")
public record KafkaTopicProperties(String orderCreated, String stockReserved, String stockRejected) {}
