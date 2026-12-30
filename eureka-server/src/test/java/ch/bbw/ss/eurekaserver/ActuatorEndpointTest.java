package ch.bbw.ss.eurekaserver;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class ActuatorEndpointTest {

    @LocalServerPort
    private int port;

    @Test
    void shouldReturnUpWhenHealthIsRequested() {
        ResponseEntity<String> response = restClient().get()
                .uri("/actuator/health")
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("UP");
    }

    @Test
    void shouldExposePrometheusMetricsWhenEndpointIsScraped() {
        ResponseEntity<String> response = restClient().get()
                .uri("/actuator/prometheus")
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("jvm_memory_used_bytes");
    }

    @Test
    void shouldNotExposeEnvEndpointWhenRequested() {
        ResponseEntity<String> response = restClient().get()
                .uri("/actuator/env")
                .retrieve()
                .onStatus(status -> true, (request, errorResponse) -> { })
                .toEntity(String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private RestClient restClient() {
        return RestClient.create("http://localhost:" + port);
    }
}
