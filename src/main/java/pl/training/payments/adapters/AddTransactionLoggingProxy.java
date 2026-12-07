package pl.training.payments.adapters;

import pl.training.payments.application.AddTransactionCommand;
import pl.training.payments.application.AddTransactionUseCase;
import pl.training.payments.domain.TransactionId;

import java.util.logging.Logger;

public final class AddTransactionLoggingProxy implements AddTransactionUseCase {

    private static final Logger LOGGER = Logger.getLogger(AddTransactionLoggingProxy.class.getName());

    private final AddTransactionUseCase target;

    public AddTransactionLoggingProxy(final AddTransactionUseCase target) {
        this.target = target;
    }

    @Override
    public TransactionId handle(final AddTransactionCommand command) {
        var cardNumber = command.cardNumber().value();
        LOGGER.info("----------------------------- Transaction start -----------------------------");
        try {
            var transactionId = target.handle(command);
            LOGGER.info("Transaction on card %s successfully completed".formatted(cardNumber));
            return transactionId;
        } catch (RuntimeException exception) {
            LOGGER.info("Transaction on card %s failed with exception: %s".formatted(cardNumber, exception.getClass().getSimpleName()));
            throw exception;
        } finally {
            LOGGER.info("------------------------------ Transaction end ------------------------------\n");
        }
    }

}
