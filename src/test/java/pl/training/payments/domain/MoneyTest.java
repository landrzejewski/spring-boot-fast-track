package pl.training.payments.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Test
    void money_cannot_be_negative() {
        assertThatThrownBy(() -> Money.of("-1", "PLN"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void money_in_different_currencies_cannot_be_added() {
        assertThatThrownBy(() -> Money.of("1", "PLN").add(Money.of("1", "EUR")))
                .isInstanceOf(MismatchedCurrencyException.class);
    }

    @Test
    void money_is_a_value_object() {
        assertThat(Money.of("10", "PLN")).isEqualTo(Money.of("10", "PLN"));
    }

    @Nested
    @DisplayName("Skala kwoty")
    class Scale {

        @ParameterizedTest(name = "{0} {2} -> {1}")
        @CsvSource({
                "10,     10.00, PLN",
                "10.005, 10.00, PLN",
                "10.015, 10.02, PLN",
                "99.999, 100.00, EUR",
                "100,    100, JPY"
        })
        void amount_is_normalized_to_currency_fraction_digits(final String amount, final String expected, final String currencyCode) {
            var money = Money.of(amount, currencyCode);

            assertThat(money.amount()).isEqualByComparingTo(expected);
            assertThat(money.amount().scale()).isEqualTo(Currency.getInstance(currencyCode).getDefaultFractionDigits());
        }

    }

    @Nested
    @DisplayName("Działania")
    class Arithmetic {

        @ParameterizedTest(name = "{0} + {1} = {2}")
        @CsvSource({"10, 5, 15", "0.10, 0.20, 0.30", "0, 0, 0"})
        void adds_amounts(final String first, final String second, final String sum) {
            MoneyAssert.assertThat(Money.of(first, "PLN").add(Money.of(second, "PLN")))
                    .hasAmount(sum)
                    .hasCurrency("PLN");
        }

        @ParameterizedTest(name = "{0} - {1} = {2}")
        @CsvSource({"10, 5, 5", "0.30, 0.10, 0.20", "7, 7, 0"})
        void subtracts_amounts(final String first, final String second, final String difference) {
            MoneyAssert.assertThat(Money.of(first, "PLN").subtract(Money.of(second, "PLN")))
                    .hasAmount(difference);
        }

        @Test
        void result_cannot_be_negative() {
            assertThatThrownBy(() -> Money.of("5", "PLN").subtract(Money.of("10", "PLN")))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("greater than or equal zero");
        }

        @Test
        void exchanges_to_other_currency() {
            MoneyAssert.assertThat(Money.of("100", "PLN").exchange(new BigDecimal("0.2345"), Currency.getInstance("EUR")))
                    .hasAmount("23.45")
                    .hasCurrency("EUR");
        }

    }

    @Nested
    @DisplayName("Niepoprawne wartości")
    class InvalidValues {

        static Stream<Arguments> invalidMoney() {
            return Stream.of(
                    Arguments.of(null, Currency.getInstance("PLN")),
                    Arguments.of(BigDecimal.ONE, null),
                    Arguments.of(new BigDecimal("-0.01"), Currency.getInstance("PLN"))
            );
        }

        @ParameterizedTest
        @MethodSource("invalidMoney")
        void cannot_be_created(final BigDecimal amount, final Currency currency) {
            assertThatThrownBy(() -> new Money(amount, currency))
                    .isInstanceOf(IllegalArgumentException.class);
        }

    }

}
