package pl.training.payments.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static pl.training.payments.domain.CardBuilder.aCard;
import static pl.training.payments.domain.TransactionType.INFLOW;
import static pl.training.payments.domain.TransactionType.PAYMENT;

@DisplayName("Karta")
class CardScenariosTest {

    @Nested
    @DisplayName("nowa")
    class NewCard {

        @Test
        void has_zero_balance_and_no_transactions() {
            var card = aCard().withCurrency("EUR").build();

            MoneyAssert.assertThat(card.getBalance()).isZero().hasCurrency("EUR");
            assertThat(card.getTransactions()).isEmpty();
        }

    }

    @Nested
    @DisplayName("z saldem 100 PLN")
    class WithBalance {

        private final CardBuilder builder = aCard().withBalance("100");

        @ParameterizedTest(name = "płatność {0} PLN jest możliwa: {1}")
        @CsvSource({"0.01, true", "99.99, true", "100, true", "100.01, false", "1000, false"})
        void accepts_payments_up_to_balance(final String amount, final boolean accepted) {
            var card = builder.build();
            var payment = builder.transaction(amount, PAYMENT);

            if (accepted) {
                assertThatNoException().isThrownBy(() -> card.registerTransaction(payment));
            } else {
                assertThatThrownBy(() -> card.registerTransaction(payment)).isInstanceOf(InsufficientBalanceException.class);
            }
        }

        @Test
        void publishes_one_event_per_registered_transaction() {
            var card = builder.build();

            card.registerTransaction(builder.transaction("10", PAYMENT));
            card.registerTransaction(builder.transaction("20", INFLOW));

            assertThat(card.pullEvents()).hasSize(2);
            assertThat(card.pullEvents()).isEmpty();
            MoneyAssert.assertThat(card.getBalance()).hasAmount("110");
        }

    }

    @Nested
    @DisplayName("odrzuca transakcję")
    class Rejections {

        @ParameterizedTest
        @EnumSource(TransactionType.class)
        void in_other_currency(final TransactionType type) {
            var card = aCard().withBalance("100").build();
            var transaction = aCard().withCurrency("EUR").transaction("1", type);

            assertThatThrownBy(() -> card.registerTransaction(transaction)).isInstanceOf(MismatchedCurrencyException.class);
        }

        @ParameterizedTest
        @EnumSource(TransactionType.class)
        void after_expiration(final TransactionType type) {
            var expiration = LocalDate.of(2030, 1, 1);
            var builder = aCard().expiringOn(expiration)
                    .withTransactionsAt(ZonedDateTime.of(2030, 1, 1, 0, 0, 0, 0, ZoneId.of("Europe/Warsaw")));
            var card = aCard().expiringOn(expiration).withBalance("100").build();

            assertThatThrownBy(() -> card.registerTransaction(builder.transaction("1", type)))
                    .isInstanceOf(InvalidTransactionTimestampException.class);
        }

    }

}
