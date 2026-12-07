package pl.training.payments.application;

import org.junit.jupiter.api.Test;
import pl.training.common.PageSpec;
import pl.training.payments.domain.*;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;

public abstract class CardRepositoryContractTest {

    protected abstract CardRepository repository();

    @Test
    void saved_card_can_be_found_by_number() {
        var card = card("1111000011110001");
        card.registerTransaction(transaction("100", TransactionType.INFLOW));
        card.registerTransaction(transaction("30", TransactionType.PAYMENT));

        repository().save(card);
        var found = repository().findByNumber(card.getNumber()).orElseThrow();

        assertThat(found.getId()).isEqualTo(card.getId());
        assertThat(found.getBalance()).isEqualTo(Money.of("70", "PLN"));
        assertThat(found.getTransactions()).extracting(Transaction::id)
                .containsExactlyElementsOf(card.getTransactions().stream().map(Transaction::id).toList());
    }

    @Test
    void unknown_card_is_not_found() {
        assertThat(repository().findByNumber(new CardNumber("1111000011119999"))).isEmpty();
    }

    @Test
    void changes_of_saved_card_are_persisted() {
        var card = repository().save(card("1111000011110002"));
        var loaded = repository().findByNumber(card.getNumber()).orElseThrow();

        loaded.registerTransaction(transaction("15", TransactionType.INFLOW));
        repository().save(loaded);

        assertThat(repository().findByNumber(card.getNumber()).orElseThrow().getBalance()).isEqualTo(Money.of("15", "PLN"));
    }

    @Test
    void cards_are_returned_in_pages_ordered_by_number() {
        repository().save(card("1111000011110013"));
        repository().save(card("1111000011110011"));
        repository().save(card("1111000011110012"));

        var page = repository().findAll(new PageSpec(0, 2));

        assertThat(page.content()).extracting(card -> card.getNumber().value())
                .containsExactly("1111000011110011", "1111000011110012");
        assertThat(page.totalPages()).isEqualTo(2);
    }

    protected Card card(final String number) {
        return new Card(new CardId(), new CardNumber(number), LocalDate.now().plusYears(1), Currency.getInstance("PLN"));
    }

    protected Transaction transaction(final String amount, final TransactionType type) {
        return new Transaction(new TransactionId(), ZonedDateTime.now(), Money.of(amount, "PLN"), type);
    }

}
