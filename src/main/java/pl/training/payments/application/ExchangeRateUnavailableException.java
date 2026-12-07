package pl.training.payments.application;

public final class ExchangeRateUnavailableException extends RuntimeException {

    public ExchangeRateUnavailableException(final String currencyCode, final Throwable cause) {
        super("Exchange rate for " + currencyCode + " is not available", cause);
    }

}
