package ch.bbw.ss.cartservice.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration of the cart service, bound from the {@code cart} prefix in {@code application.yml}.
 *
 * <p>Acceptance criterion K4: the cart TTL is 7 days and comes from {@code application.yml}.
 *
 * <p>Tests: {@code CartServiceTest#shouldSetTtlFromPropertiesWhenSavingCart},
 * {@code CartIntegrationTest#shouldSetExpiryWhenCartIsSaved}.
 *
 * @param ttl time after which an untouched cart expires in Redis
 */
@ConfigurationProperties("cart")
public record CartProperties(Duration ttl) {
}
