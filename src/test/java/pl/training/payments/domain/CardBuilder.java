package pl.training.payments.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

public final class CardBuilder {

    private CardNumber number = new CardNumber("1234567890123456");
    private LocalDate expiration = LocalDate.of(2030, 1, 1);
    private Currency currency = Currency.getInstance("PLN");
    private ZonedDateTime transactionTime = ZonedDateTime.of(2029, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Warsaw"));
    private final List<String> inflows = new ArrayList<>();

    public static CardBuilder aCard() {
        return new CardBuilder();
    }

    public CardBuilder withNumber(final String number) {
        this.number = new CardNumber(number);
        return this;
    }

    public CardBuilder withCurrency(final String currencyCode) {
        this.currency = Currency.getInstance(currencyCode);
        return this;
    }

    public CardBuilder expiringOn(final LocalDate expiration) {
        this.expiration = expiration;
        return this;
    }

    public CardBuilder withTransactionsAt(final ZonedDateTime transactionTime) {
        this.transactionTime = transactionTime;
        return this;
    }

    public CardBuilder withBalance(final String amount) {
        inflows.add(amount);
        return this;
    }

    public Card build() {
        var card = new Card(new CardId(), number, expiration, currency);
        inflows.forEach(amount -> card.registerTransaction(transaction(amount, TransactionType.INFLOW)));
        card.pullEvents();
        return card;
    }

    public Transaction transaction(final String amount, final TransactionType type) {
        return new Transaction(new TransactionId(), transactionTime, new Money(new BigDecimal(amount), currency), type);
    }

}
