package ch.bbw.ss.productservice;

import static org.assertj.core.api.Assertions.assertThat;

import ch.bbw.ss.productservice.domain.Product;
import ch.bbw.ss.productservice.repository.ProductRepository;
import ch.bbw.ss.productservice.web.dto.ProductResponse;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.testcontainers.utility.DockerImageName;

/**
 * Tests for issue #9, acceptance criterion 4 (own PostgreSQL database) and 5 (Swagger documentation).
 */
@Testcontainers
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "eureka.client.enabled=false")
@EmbeddedKafka(partitions = 1,
        topics = {"order-created", "stock-reserved", "stock-rejected"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class ProductIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:17"));

    @LocalServerPort
    private int port;

    @Autowired
    private ProductRepository productRepository;

    private RestClient client;

    @BeforeEach
    void setUp() {
        productRepository.deleteAll();
        client = RestClient.create("http://localhost:" + port);
    }

    @Test
    void shouldPersistProductWhenCreatedViaRest() {
        // Given
        String body = """
                {"name": "Espresso", "description": "Strong coffee", "price": 3.50, "stock": 10}
                """;

        // When
        ResponseEntity<Void> response = client.post()
                .uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toBodilessEntity();

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        List<Product> storedProducts = productRepository.findAll();
        assertThat(storedProducts).hasSize(1);
        assertThat(storedProducts.getFirst().getName()).isEqualTo("Espresso");
        assertThat(storedProducts.getFirst().getPrice()).isEqualByComparingTo("3.50");
        assertThat(storedProducts.getFirst().getStock()).isEqualTo(10);
    }

    @Test
    void shouldReturnStoredProductWhenGetByIdIsCalled() {
        // Given
        Product stored = productRepository.save(new Product("Latte", "Milk coffee", new BigDecimal("4.80"), 5));

        // When
        ResponseEntity<ProductResponse> response = client.get()
                .uri("/api/products/{id}", stored.getId())
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toEntity(ProductResponse.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(stored.getId());
        assertThat(response.getBody().name()).isEqualTo("Latte");
        assertThat(response.getBody().price()).isEqualByComparingTo("4.80");
        assertThat(response.getBody().stock()).isEqualTo(5);
    }

    @Test
    void shouldExposeProductEndpointsWhenApiDocsIsRequested() {
        // Given
        String apiDocsPath = "/v3/api-docs";

        // When
        ResponseEntity<String> response = client.get()
                .uri(apiDocsPath)
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toEntity(String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .contains("\"/api/products\"")
                .contains("\"/api/products/{id}\"");
    }
}
