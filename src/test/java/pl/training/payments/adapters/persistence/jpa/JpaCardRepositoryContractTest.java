package pl.training.payments.adapters.persistence.jpa;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import pl.training.payments.application.CardRepository;
import pl.training.payments.application.CardRepositoryContractTest;

@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({JpaCardRepositoryAdapter.class, JpaCardMapper.class})
class JpaCardRepositoryContractTest extends CardRepositoryContractTest {

    @Autowired
    private JpaCardRepositoryAdapter adapter;
    @Autowired
    private PlatformTransactionManager transactionManager;
    private TransactionStatus transaction;

    @BeforeEach
    void beginTransaction() {
        transaction = transactionManager.getTransaction(new DefaultTransactionDefinition());
    }

    @AfterEach
    void rollbackTransaction() {
        transactionManager.rollback(transaction);
    }

    @Override
    protected CardRepository repository() {
        return adapter;
    }

}
