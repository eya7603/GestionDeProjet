package tn.esprit.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test d'intégration : vérifie que l'endpoint /actuator/prometheus est bien exposé.
 * C'est cet endpoint que Prometheus vient "scraper" pour la supervision.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ActuatorPrometheusTest {

    @Value("${local.server.port}")
    int port;

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build();
        return HttpClient.newHttpClient().send(req, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void healthEstUp() throws Exception {
        HttpResponse<String> r = get("/actuator/health");
        assertEquals(200, r.statusCode());
        assertTrue(r.body().contains("UP"));
    }

    @Test
    void prometheusExposeLesMetriques() throws Exception {
        HttpResponse<String> r = get("/actuator/prometheus");
        assertEquals(200, r.statusCode());
        assertTrue(r.body().contains("jvm_memory_used_bytes"));
    }
}
