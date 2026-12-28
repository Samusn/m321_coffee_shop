package ch.bbw.ss.cartservice.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration of the cart service, bound from the {@code cart} prefix in {@code application.yml}.
 *
 * @param ttl time after which an untouched cart expires in Redis
 */
@ConfigurationProperties("cart")
public record CartProperties(Duration ttl) {}
