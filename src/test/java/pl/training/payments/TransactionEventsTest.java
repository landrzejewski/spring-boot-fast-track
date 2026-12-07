package pl.training.payments;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import pl.training.payments.application.DateTimeProvider;
import pl.training.payments.application.TransactionAdded;
import pl.training.payments.application.TransactionEventPublisher;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@RecordApplicationEvents
@WithMockUser(roles = {"ADMINS", "DEVELOPERS"})
class TransactionEventsTest {

    private static final ZonedDateTime NOW = ZonedDateTime.of(2026, 1, 1, 12, 0, 0, 0, ZoneId.of("Europe/Warsaw"));
    private static final AtomicReference<ZonedDateTime> CURRENT_TIME = new AtomicReference<>(NOW);

    @TestBean
    private DateTimeProvider timeProvider;
    @MockitoSpyBean
    private TransactionEventPublisher transactionEventPublisher;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ApplicationEvents applicationEvents;

    static DateTimeProvider timeProvider() {
        return CURRENT_TIME::get;
    }

    @Test
    void registered_transaction_is_published_as_application_event() throws Exception {
        CURRENT_TIME.set(NOW);
        var cardLocation = addCard();

        addTransaction(cardLocation, "100").andExpect(status().isCreated());

        verify(transactionEventPublisher).publish(any(TransactionAdded.class));
        assertThat(applicationEvents.stream(TransactionAdded.class))
                .singleElement()
                .satisfies(event -> {
                    assertThat(event.amount()).isEqualByComparingTo("100");
                    assertThat(event.timestamp()).isEqualTo(NOW);
                });
    }

    @Test
    void transaction_after_card_expiration_is_rejected() throws Exception {
        CURRENT_TIME.set(NOW);
        var cardLocation = addCard();
        CURRENT_TIME.set(NOW.plusYears(2));

        addTransaction(cardLocation, "100")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("urn:problem:payments:InvalidTransactionTimestampException"));

        verify(transactionEventPublisher, never()).publish(any());
        assertThat(applicationEvents.stream(TransactionAdded.class)).isEmpty();
    }

    private String addCard() throws Exception {
        return mockMvc.perform(post("/api/cards").contentType(MediaType.APPLICATION_JSON).content("""
                        {"currencyCode": "PLN"}
                        """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private ResultActions addTransaction(final String cardLocation, final String amount) throws Exception {
        return mockMvc.perform(post(cardLocation + "/transactions").contentType(MediaType.APPLICATION_JSON).content("""
                {"type": "IN", "amount": %s, "currencyCode": "PLN"}
                """.formatted(amount)));
    }

}
