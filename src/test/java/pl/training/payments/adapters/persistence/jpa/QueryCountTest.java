package pl.training.payments.adapters.persistence.jpa;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Sql("/sql/cards.sql")
class QueryCountTest {

    @Autowired
    private SpringDataCardRepository repository;
    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private EntityManagerFactory entityManagerFactory;
    private Statistics statistics;

    @BeforeEach
    void beforeEach() {
        entityManager.clear();
        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
    }

    @Test
    void entity_graph_loads_card_with_transactions_in_one_query() {
        var card = repository.findByNumber("5000000000000001").orElseThrow();
        card.getTransactions().size();

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void lazy_collections_are_loaded_in_batches_instead_of_n_plus_one_queries() {
        var cards = repository.findAll(Sort.by("number"));
        cards.forEach(card -> card.getTransactions().size());

        assertThat(cards).hasSize(3);
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
    }

    @Test
    void test_entity_manager_reads_data_prepared_by_sql_script() {
        var card = entityManager.find(CardEntity.class, "00000000-0000-0000-0000-000000000002");

        assertThat(card.getNumber()).isEqualTo("5000000000000002");
        assertThat(card.getBalance()).isEqualByComparingTo("30");
    }

}
