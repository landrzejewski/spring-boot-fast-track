package pl.training.payments.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.training.payments.domain.CardTestFixtures.*;
import static pl.training.payments.domain.TransactionType.INFLOW;

class CardTest {

    @Test
    void new_card_has_zero_balance() {
        var card = plnCard();

        assertThat(card.getBalance()).isEqualTo(Money.zero(PLN));
    }

    @Test
    void inflow_increases_balance() {
        var card = plnCard();

        card.registerTransaction(inflow("100"));

        assertThat(card.getBalance()).isEqualTo(Money.of("100", "PLN"));
    }

    @Test
    void payment_decreases_balance() {
        var card = plnCard();
        card.registerTransaction(inflow("100"));

        card.registerTransaction(payment("40"));

        assertThat(card.getBalance()).isEqualTo(Money.of("60", "PLN"));
    }

    @Test
    void payment_is_rejected_when_balance_is_insufficient() {
        var card = plnCard();

        assertThatThrownBy(() -> card.registerTransaction(payment("1")))
                .isInstanceOf(InsufficientBalanceException.class);
        assertThat(card.getTransactions()).isEmpty();
    }

    @Test
    void transaction_in_other_currency_is_rejected() {
        var card = plnCard();

        assertThatThrownBy(() -> card.registerTransaction(transaction("10", EUR, INFLOW, BEFORE_EXPIRATION)))
                .isInstanceOf(MismatchedCurrencyException.class);
    }

    @Test
    void transaction_after_expiration_is_rejected() {
        var card = plnCard();

        assertThatThrownBy(() -> card.registerTransaction(transaction("10", PLN, INFLOW, AFTER_EXPIRATION)))
                .isInstanceOf(InvalidTransactionTimestampException.class);
    }

    @Test
    void registered_transaction_produces_domain_event() {
        var card = plnCard();
        var transaction = inflow("100");

        card.registerTransaction(transaction);

        assertThat(card.pullEvents()).containsExactly(new TransactionRegistered(CARD_NUMBER, transaction));
        assertThat(card.pullEvents()).isEmpty();
    }

    @Test
    void restored_card_has_balance_but_no_events() {
        var card = Card.restore(new CardId(), CARD_NUMBER, EXPIRATION, PLN, java.util.List.of(inflow("100"), payment("30")));

        assertThat(card.getBalance()).isEqualTo(Money.of("70", "PLN"));
        assertThat(card.pullEvents()).isEmpty();
    }

}
