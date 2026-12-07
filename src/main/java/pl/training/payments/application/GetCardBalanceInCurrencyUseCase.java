package pl.training.payments.application;

import pl.training.payments.domain.CardNumber;
import pl.training.payments.domain.Money;

import java.util.Currency;

public interface GetCardBalanceInCurrencyUseCase {

    Money handle(CardNumber cardNumber, Currency currency);

}
