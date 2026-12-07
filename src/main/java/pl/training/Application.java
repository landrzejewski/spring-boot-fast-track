package pl.training;

import pl.training.common.PageSpec;
import pl.training.payments.PaymentsConfiguration;
import pl.training.payments.application.AddCardCommand;
import pl.training.payments.application.AddTransactionCommand;
import pl.training.payments.domain.DomainException;
import pl.training.payments.domain.Money;

import java.util.Currency;
import java.util.logging.Logger;

import static pl.training.payments.domain.TransactionType.INFLOW;
import static pl.training.payments.domain.TransactionType.PAYMENT;

public class Application {

    private static final Logger LOGGER = Logger.getLogger(Application.class.getName());
    private static final Currency PLN = Currency.getInstance("PLN");

    static void main() {
        System.setProperty("java.util.logging.SimpleFormatter.format", "%4$s: %5$s%n");

        var paymentsConfiguration = new PaymentsConfiguration();
        var addCardUseCase = paymentsConfiguration.addCardUseCase();
        var addTransactionUseCase = paymentsConfiguration.addTransactionUseCase();
        var getCardUseCase = paymentsConfiguration.getCardUseCase();
        var getCardsUseCase = paymentsConfiguration.getCardsUseCase();

        //----------------------------------------------------------------------------------------------

        var cardNumber = addCardUseCase.handle(new AddCardCommand(PLN));

        addTransactionUseCase.handle(new AddTransactionCommand(cardNumber, Money.of("1000", "PLN"), INFLOW));
        addTransactionUseCase.handle(new AddTransactionCommand(cardNumber, Money.of("200", "PLN"), PAYMENT));
        try {
            addTransactionUseCase.handle(new AddTransactionCommand(cardNumber, Money.of("5000", "PLN"), PAYMENT));
        } catch (DomainException exception) {
            LOGGER.info("Rejected: " + exception.getMessage());
        }

        getCardsUseCase.handle(new PageSpec(0, 10))
                .content()
                .forEach(card -> LOGGER.info(card.toString()));

        LOGGER.info(getCardUseCase.handle(cardNumber).toString());
    }

}
