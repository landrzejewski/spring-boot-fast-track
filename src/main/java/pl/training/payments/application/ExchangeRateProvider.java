package pl.training.payments.application;

import java.math.BigDecimal;
import java.util.Currency;

public interface ExchangeRateProvider {

    BigDecimal getExchangeRate(Currency from, Currency to);

}
