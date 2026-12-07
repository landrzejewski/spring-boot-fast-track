package pl.training.payments.application;

import pl.training.payments.domain.CardNumber;
import pl.training.payments.domain.Money;
import pl.training.payments.domain.TransactionType;

import java.math.BigDecimal;

import static java.util.Objects.requireNonNull;

public record AddTransactionCommand(CardNumber cardNumber, Money value, TransactionType type) {

    public AddTransactionCommand {
        requireNonNull(cardNumber, "cardNumber is required");
        requireNonNull(value, "value is required");
        requireNonNull(type, "type is required");
        if (value.amount().compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Transaction value must be positive");
        }
    }

}
