package pl.training.payments.application;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

public record TransactionAdded(String cardNumber, String transactionId, String type,
                               BigDecimal amount, String currencyCode, ZonedDateTime timestamp) {
}
