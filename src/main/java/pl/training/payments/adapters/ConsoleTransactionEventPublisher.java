package pl.training.payments.adapters;

import pl.training.common.annotations.Adapter;
import pl.training.payments.application.TransactionAdded;
import pl.training.payments.application.TransactionEventPublisher;

import java.util.logging.Logger;

@Adapter
public class ConsoleTransactionEventPublisher implements TransactionEventPublisher {

    private static final Logger LOGGER = Logger.getLogger(ConsoleTransactionEventPublisher.class.getName());

    @Override
    public void publish(final TransactionAdded event) {
        LOGGER.info("New %s transaction on card %s: %s %s".formatted(event.type(), event.cardNumber(), event.amount(), event.currencyCode()));
    }

}
