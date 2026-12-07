package pl.training.payments.adapters.persistence.jpa;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import pl.training.payments.application.CardNumberGenerator;

@Component
@Profile("demo & !mongo")
@Order(4)
class TransactionExamples implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionExamples.class);

    private final TransactionalOperations operations;
    private final TransactionTemplate transactionTemplate;
    private final CardNumberGenerator cardNumberGenerator;

    TransactionExamples(final TransactionalOperations operations, final TransactionTemplate transactionTemplate,
                        final CardNumberGenerator cardNumberGenerator) {
        this.operations = operations;
        this.transactionTemplate = transactionTemplate;
        this.cardNumberGenerator = cardNumberGenerator;
    }

    @Override
    public void run(final ApplicationArguments args) {
        var required = nextNumber();
        var requiresNew = nextNumber();
        try {
            transactionTemplate.executeWithoutResult(status -> {
                operations.saveInCurrentTransaction(required);
                operations.saveInNewTransaction(requiresNew);
                throw new IllegalStateException("rollback");
            });
        } catch (IllegalStateException exception) {
            LOGGER.info("Outer transaction rolled back");
        }
        LOGGER.info("REQUIRED saved: {}, REQUIRES_NEW saved: {}", operations.exists(required), operations.exists(requiresNew));

        var checked = nextNumber();
        try {
            operations.saveAndThrowChecked(checked);
        } catch (Exception exception) {
            LOGGER.info("Checked exception, default rules -> saved: {}", operations.exists(checked));
        }
        var checkedWithRollback = nextNumber();
        try {
            operations.saveAndThrowCheckedWithRollback(checkedWithRollback);
        } catch (Exception exception) {
            LOGGER.info("Checked exception, rollbackFor = Exception.class -> saved: {}", operations.exists(checkedWithRollback));
        }

        operations.readOnly();
        operations.selfInvocation(nextNumber());
    }

    private String nextNumber() {
        return cardNumberGenerator.getNext().value();
    }

}
