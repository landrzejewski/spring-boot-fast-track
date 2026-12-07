package pl.training.payments.adapters.rest;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import pl.training.common.validation.Base;
import pl.training.common.validation.Extended;
import pl.training.common.validation.Range;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

record AddCardRequest(@NotNull @Pattern(regexp = "[A-Z]{3}") String currencyCode) {
}

record AddTransactionRequest(@NotNull(groups = Base.class) @Range(minValue = 1, maxValue = 10_000, groups = Extended.class) BigDecimal amount,
                             @NotNull(groups = Base.class) @Pattern(regexp = "[A-Z]{3}", groups = Base.class) String currencyCode,
                             @NotNull(groups = Base.class) TransactionTypeDto type) {
}

enum TransactionTypeDto {

    IN, OUT

}

record CardNumberResponse(String number) {
}

record TransactionIdResponse(String id) {
}

record CardResponse(String number, LocalDate expiration, BigDecimal balance, String currencyCode, int transactionsCount) {
}

record CardResponseV2(String number, LocalDate expiration, MoneyResponse balance, int transactionsCount) {
}

record MoneyResponse(BigDecimal amount, String currencyCode) {
}

record PageResponse<T>(List<T> content, int pageIndex, int pageSize, int totalPages) {
}

record TransactionEventResponse(String cardNumber, String transactionId, String type, BigDecimal amount, String currencyCode,
                                ZonedDateTime timestamp) {
}
