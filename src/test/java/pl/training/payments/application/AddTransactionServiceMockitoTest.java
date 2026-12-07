package pl.training.payments.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.training.payments.domain.*;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static pl.training.payments.domain.CardBuilder.aCard;
import static pl.training.payments.domain.TransactionType.INFLOW;
import static pl.training.payments.domain.TransactionType.PAYMENT;

@ExtendWith(MockitoExtension.class)
class AddTransactionServiceMockitoTest {

    private static final ZonedDateTime NOW = ZonedDateTime.of(2026, 1, 1, 12, 0, 0, 0, ZoneId.of("Europe/Warsaw"));

    @Mock
    private DateTimeProvider dateTimeProvider;
    @Mock
    private TransactionEventPublisher eventPublisher;
    @Mock
    private CardRepository cardRepository;
    @InjectMocks
    private AddTransactionService addTransaction;
    @Captor
    private ArgumentCaptor<TransactionAdded> event;

    @Test
    void transaction_is_saved_and_event_is_published() {
        var card = aCard().build();
        given(cardRepository.findByNumber(card.getNumber())).willReturn(Optional.of(card));
        given(dateTimeProvider.getZonedDateTime()).willReturn(NOW);

        var transactionId = addTransaction.handle(new AddTransactionCommand(card.getNumber(), Money.of("50", "PLN"), INFLOW));

        then(cardRepository).should().save(card);
        then(eventPublisher).should().publish(event.capture());
        assertThat(event.getValue().transactionId()).isEqualTo(transactionId.value().toString());
        assertThat(event.getValue().amount()).isEqualByComparingTo("50");
        assertThat(event.getValue().type()).isEqualTo("INFLOW");
    }

    @Test
    void rejected_transaction_is_neither_saved_nor_published() {
        var card = aCard().build();
        given(cardRepository.findByNumber(card.getNumber())).willReturn(Optional.of(card));
        given(dateTimeProvider.getZonedDateTime()).willReturn(NOW);

        assertThatThrownBy(() -> addTransaction.handle(new AddTransactionCommand(card.getNumber(), Money.of("50", "PLN"), PAYMENT)))
                .isInstanceOf(InsufficientBalanceException.class);

        then(cardRepository).should(never()).save(any());
        then(eventPublisher).shouldHaveNoInteractions();
    }

    @Test
    void missing_card_is_reported() {
        var cardNumber = new CardNumber("9999888877776666");
        given(cardRepository.findByNumber(cardNumber)).willReturn(Optional.empty());

        assertThatThrownBy(() -> addTransaction.handle(new AddTransactionCommand(cardNumber, Money.of("1", "PLN"), INFLOW)))
                .isInstanceOf(CardNotFoundException.class);
    }

}
