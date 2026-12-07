package pl.training;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@AutoConfigureRestTestClient
class PaymentsApplicationIT {

    @Autowired
    private RestTestClient restTestClient;
    @Autowired
    private JdbcClient jdbcClient;
    @LocalServerPort
    private int port;

    @Test
    void database_schema_is_migrated_on_postgresql() {
        var database = jdbcClient.sql("select version()").query(String.class).single();
        var migrations = jdbcClient.sql("select count(*) from flyway_schema_history where success").query(Long.class).single();

        assertThat(database).startsWith("PostgreSQL 19");
        assertThat(migrations).isEqualTo(4);
    }

    @Test
    void card_lifecycle_over_http() {
        var location = restTestClient.post().uri("/api/cards")
                .headers(headers -> headers.setBasicAuth("ala", "ala123"))
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"currencyCode": "PLN"}
                        """)
                .exchange()
                .expectStatus().isCreated()
                .returnResult(String.class)
                .getResponseHeaders().getLocation();

        restTestClient.post().uri(location + "/transactions")
                .headers(headers -> headers.setBasicAuth("jan", "jan123"))
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"type": "IN", "amount": 250, "currencyCode": "PLN"}
                        """)
                .exchange()
                .expectStatus().isCreated();

        restTestClient.get().uri(location)
                .headers(headers -> headers.setBasicAuth("jan", "jan123"))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.balance").isEqualTo(250.0)
                .jsonPath("$.transactionsCount").isEqualTo(1);
    }

    @Test
    void user_without_admin_group_cannot_add_card() {
        restTestClient.post().uri("/api/cards")
                .headers(headers -> headers.setBasicAuth("jan", "jan123"))
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"currencyCode": "PLN"}
                        """)
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void new_transactions_are_streamed_as_server_sent_events() {
        var events = new CopyOnWriteArrayList<String>();
        var connected = new AtomicBoolean();
        var credentials = Base64.getEncoder().encodeToString("jan:jan123".getBytes());
        var request = HttpRequest.newBuilder(URI.create("http://localhost:%d/api/cards/transactions/stream".formatted(port)))
                .header("Authorization", "Basic " + credentials)
                .header("Accept", MediaType.TEXT_EVENT_STREAM_VALUE)
                .build();
        var httpClient = HttpClient.newHttpClient();
        try {
            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofLines())
                    .thenAccept(response -> {
                        connected.set(true);
                        response.body().forEach(events::add);
                    });
            await().atMost(Duration.ofSeconds(5)).untilTrue(connected);

            var location = restTestClient.post().uri("/api/cards")
                    .headers(headers -> headers.setBasicAuth("ala", "ala123"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("""
                            {"currencyCode": "PLN"}
                            """)
                    .exchange()
                    .returnResult(String.class)
                    .getResponseHeaders().getLocation();
            restTestClient.post().uri(location + "/transactions")
                    .headers(headers -> headers.setBasicAuth("jan", "jan123"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("""
                            {"type": "IN", "amount": 75, "currencyCode": "PLN"}
                            """)
                    .exchange()
                    .expectStatus().isCreated();

            await().atMost(Duration.ofSeconds(5)).until(() -> events.stream().anyMatch(line -> line.startsWith("data:") && line.contains("75")));
            assertThat(events).contains("event:transaction");
        } finally {
            httpClient.shutdownNow();
        }
    }

}
