package pl.training.payments.adapters.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.event.TransactionalEventListener;
import pl.training.common.annotations.Adapter;
import pl.training.payments.application.TransactionAdded;

import static org.springframework.transaction.event.TransactionPhase.AFTER_COMMIT;

@Adapter
class TransactionAddedLogger {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionAddedLogger.class);

    @TransactionalEventListener(phase = AFTER_COMMIT, fallbackExecution = true)
    void onTransactionAdded(final TransactionAdded event) {
        LOGGER.info("New {} transaction on card {}: {} {}", event.type(), event.cardNumber(), event.amount(), event.currencyCode());
    }

}
