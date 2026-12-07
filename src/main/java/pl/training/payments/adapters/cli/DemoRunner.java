package pl.training.payments.adapters.cli;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import pl.training.common.PageSpec;
import pl.training.common.annotations.Adapter;
import pl.training.payments.application.*;
import pl.training.payments.domain.DomainException;
import pl.training.payments.domain.Money;

import java.util.Currency;
import java.util.List;
import java.util.Map;

import static pl.training.payments.domain.TransactionType.INFLOW;
import static pl.training.payments.domain.TransactionType.PAYMENT;

@Adapter
@Profile("demo")
@Order(1)
class DemoRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DemoRunner.class);
    private static final Currency PLN = Currency.getInstance("PLN");

    private final AddCardUseCase addCard;
    private final AddTransactionUseCase addTransaction;
    private final GetCardsUseCase getCards;
    private GetCardUseCase getCard;

    DemoRunner(final AddCardUseCase addCard, final AddTransactionUseCase addTransaction, final GetCardsUseCase getCards,
               final List<CardNumberGenerator> generators, final Map<String, CardNumberGenerator> generatorsByName,
               final DateTimeProvider firstProvider, final DateTimeProvider secondProvider) {
        this.addCard = addCard;
        this.addTransaction = addTransaction;
        this.getCards = getCards;
        LOGGER.info("Generators: {}", generators);
        LOGGER.info("Generators by name: {}", generatorsByName.keySet());
        LOGGER.info("Same DateTimeProvider instance: {}", firstProvider == secondProvider);
    }

    @Autowired
    void setGetCard(final GetCardUseCase getCard) {
        this.getCard = getCard;
    }

    @Override
    public void run(final ApplicationArguments args) {
        var cardNumber = addCard.handle(new AddCardCommand(PLN));
        addTransaction.handle(new AddTransactionCommand(cardNumber, Money.of("1000", "PLN"), INFLOW));
        addTransaction.handle(new AddTransactionCommand(cardNumber, Money.of("200", "PLN"), PAYMENT));
        try {
            addTransaction.handle(new AddTransactionCommand(cardNumber, Money.of("5000", "PLN"), PAYMENT));
        } catch (DomainException exception) {
            LOGGER.info("Rejected: {}", exception.getMessage());
        }
        LOGGER.info("{}", getCards.handle(new PageSpec(0, 10)));
        LOGGER.info("{}", getCard.handle(cardNumber));
        try {
            getCard.handle("123");
        } catch (IllegalArgumentException exception) {
            LOGGER.info("Rejected: {}", exception.getMessage());
        }
    }

}
