package pl.training.payments.adapters.persistence.jpa;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.util.UUID;

@Component
class TransactionalOperations {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionalOperations.class);

    private final SpringDataCardRepository repository;

    TransactionalOperations(final SpringDataCardRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void saveInCurrentTransaction(final String number) {
        logTransaction("REQUIRED");
        repository.save(newCard(number));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveInNewTransaction(final String number) {
        logTransaction("REQUIRES_NEW");
        repository.save(newCard(number));
    }

    @Transactional
    public void saveAndThrowChecked(final String number) throws Exception {
        repository.save(newCard(number));
        throw new Exception("checked exception");
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveAndThrowCheckedWithRollback(final String number) throws Exception {
        repository.save(newCard(number));
        throw new Exception("checked exception");
    }

    @Transactional(readOnly = true)
    public void readOnly() {
        logTransaction("readOnly");
    }

    public void selfInvocation(final String number) {
        saveInNewTransaction(number);
    }

    boolean exists(final String number) {
        return repository.findByNumber(number).isPresent();
    }

    private void logTransaction(final String label) {
        LOGGER.info("{} -> transaction: {}, active: {}, readOnly: {}", label,
                TransactionSynchronizationManager.getCurrentTransactionName(),
                TransactionSynchronizationManager.isActualTransactionActive(),
                TransactionSynchronizationManager.isCurrentTransactionReadOnly());
    }

    private CardEntity newCard(final String number) {
        return new CardEntity(UUID.randomUUID().toString(), number, LocalDate.now().plusYears(1), "PLN");
    }

}
