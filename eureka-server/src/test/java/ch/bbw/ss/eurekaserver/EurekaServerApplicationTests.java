package ch.bbw.ss.eurekaserver;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/**
 * Tests for issue #5: the eureka-server module starts and serves its dashboard.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class EurekaServerApplicationTests {

    @LocalServerPort
    private int port;

    /**
     * Acceptance criterion 2: the eureka-server module starts.
     */
    @Test
    void contextLoads() {
    }

    /**
     * Acceptance criterion 3: the Eureka dashboard is reachable.
     */
    @Test
    void shouldReturnDashboardWhenRootIsRequested() {
        // Given
        RestClient client = RestClient.create("http://localhost:" + port);

        // When
        ResponseEntity<String> response = client.get()
                .uri("/")
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toEntity(String.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getContentType()).isNotNull();
        assertThat(response.getHeaders().getContentType().isCompatibleWith(MediaType.TEXT_HTML)).isTrue();
        assertThat(response.getBody()).contains("Eureka");
    }
}
