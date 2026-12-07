package pl.training.payments;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import pl.training.payments.adapters.RandomCardNumberGenerator;
import pl.training.payments.adapters.SequentialCardNumberGenerator;
import pl.training.payments.application.*;

/*
 Composition root modułu płatności. Use case'y to zwykłe klasy bez adnotacji Springa -
 rejestrujemy je jako beany tutaj, dzięki czemu warstwa aplikacji nie zależy od frameworka.
 Adaptery (@Adapter) Spring znajduje sam przez component scan.
 */
// @Profile("dev")
@Configuration
public class PaymentsConfiguration {

    // @Scope("prototype")
    @Bean(name = {"addCardUseCase", "addCard"}, initMethod = "init", destroyMethod = "destroy")
    public AddCardUseCase addCardUseCase(/*@Qualifier("sequentialCardNumberGenerator")*/ final CardNumberGenerator cardNumberGenerator,
                                         final DateTimeProvider dateTimeProvider, final CardRepository cardRepository) {
        // return new AddCardService(randomCardNumberGenerator(16), dateTimeProvider, cardRepository);
        return new AddCardService(cardNumberGenerator, dateTimeProvider, cardRepository);
    }

    @Bean
    public AddTransactionUseCase addTransactionUseCase(final DateTimeProvider timeProvider,
                                                       final TransactionEventPublisher transactionEventPublisher,
                                                       final CardRepository cardRepository) {
        return new AddTransactionService(timeProvider, transactionEventPublisher, cardRepository);
    }

    @Bean
    public GetCardUseCase getCardUseCase(final CardRepository cardRepository) {
        return new GetCardService(cardRepository);
    }

    @Bean
    public GetCardsUseCase getCardsUseCase(final CardRepository cardRepository) {
        return new GetCardsService(cardRepository);
    }

    @Bean
    public GetCardBalanceInCurrencyUseCase getCardBalanceInCurrencyUseCase(final GetCardUseCase getCardUseCase,
                                                                           final ExchangeRateProvider exchangeRateProvider) {
        return new GetCardBalanceInCurrencyService(getCardUseCase, exchangeRateProvider);
    }

    @Primary
    @Bean
    public CardNumberGenerator randomCardNumberGenerator(@Value("${payments.card-number-length}") final int length) {
        return new RandomCardNumberGenerator(length);
    }

    // @Profile("dev")
    @Bean
    public CardNumberGenerator sequentialCardNumberGenerator(@Value("${payments.card-number-length}") final int length) {
        return new SequentialCardNumberGenerator(length);
    }

}
