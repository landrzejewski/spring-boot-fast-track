package pl.training.payments.application;

import pl.training.payments.domain.CardNumber;
import pl.training.payments.domain.Money;

import java.util.Currency;

public class GetCardBalanceInCurrencyService implements GetCardBalanceInCurrencyUseCase {

    private final GetCardUseCase getCardUseCase;
    private final ExchangeRateProvider exchangeRateProvider;

    public GetCardBalanceInCurrencyService(final GetCardUseCase getCardUseCase, final ExchangeRateProvider exchangeRateProvider) {
        this.getCardUseCase = getCardUseCase;
        this.exchangeRateProvider = exchangeRateProvider;
    }

    @Override
    public Money handle(final CardNumber cardNumber, final Currency currency) {
        var balance = getCardUseCase.handle(cardNumber).balance();
        if (balance.hasCurrency(currency)) {
            return balance;
        }
        var rate = exchangeRateProvider.getExchangeRate(balance.currency(), currency);
        return balance.exchange(rate, currency);
    }

}
