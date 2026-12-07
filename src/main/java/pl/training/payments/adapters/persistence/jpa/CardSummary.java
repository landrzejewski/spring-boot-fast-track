package pl.training.payments.adapters.persistence.jpa;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CardSummary(String number, LocalDate expiration, BigDecimal balance, String currencyCode) {
}
