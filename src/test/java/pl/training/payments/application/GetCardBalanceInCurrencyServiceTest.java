package pl.training.payments.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pl.training.payments.domain.CardNumber;
import pl.training.payments.domain.Money;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.training.payments.domain.TransactionType.INFLOW;

class GetCardBalanceInCurrencyServiceTest {

    private static final CardNumber CARD_NUMBER = new CardNumber("1111222233334444");
    private static final ZonedDateTime NOW = ZonedDateTime.of(2026, 1, 1, 12, 0, 0, 0, ZoneId.of("Europe/Warsaw"));

    private final CardRepository cardRepository = new InMemoryCardRepository();
    private final GetCardBalanceInCurrencyUseCase getBalance =
            new GetCardBalanceInCurrencyService(new GetCardService(cardRepository), (from, to) -> new BigDecimal("0.25"));

    @BeforeEach
    void beforeEach() {
        new AddCardService(() -> CARD_NUMBER, () -> NOW, cardRepository).handle(new AddCardCommand(Currency.getInstance("PLN")));
        new AddTransactionService(() -> NOW, event -> {
        }, cardRepository).handle(new AddTransactionCommand(CARD_NUMBER, Money.of("100", "PLN"), INFLOW));
    }

    @Test
    void balance_in_card_currency_is_returned_without_conversion() {
        assertThat(getBalance.handle(CARD_NUMBER, Currency.getInstance("PLN"))).isEqualTo(Money.of("100", "PLN"));
    }

    @Test
    void balance_is_converted_using_exchange_rate() {
        assertThat(getBalance.handle(CARD_NUMBER, Currency.getInstance("EUR"))).isEqualTo(Money.of("25", "EUR"));
    }

}
