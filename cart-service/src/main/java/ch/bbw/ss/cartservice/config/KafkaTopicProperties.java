package ch.bbw.ss.cartservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Kafka topic names, bound from the {@code kafka.topics} prefix in {@code application.yml}.
 *
 * @param stockReserved topic with successful stock reservations
 */
@ConfigurationProperties("kafka.topics")
public record KafkaTopicProperties(String stockReserved) {}
