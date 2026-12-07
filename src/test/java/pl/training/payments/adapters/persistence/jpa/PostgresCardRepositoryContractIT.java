package pl.training.payments.adapters.persistence.jpa;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import pl.training.payments.application.CardRepository;
import pl.training.payments.application.CardRepositoryContractTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({JpaCardRepositoryAdapter.class, JpaCardMapper.class})
class PostgresCardRepositoryContractIT extends CardRepositoryContractTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19-alpine");

    @Autowired
    private JpaCardRepositoryAdapter adapter;
    @Autowired
    private SpringDataCardRepository springDataRepository;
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

    @Test
    void native_query_works_on_postgresql() {
        adapter.save(card("2222000022220001"));

        assertThat(springDataRepository.findStatistics()).extracting(CardStatistics::getNumber).contains("2222000022220001");
    }

}
