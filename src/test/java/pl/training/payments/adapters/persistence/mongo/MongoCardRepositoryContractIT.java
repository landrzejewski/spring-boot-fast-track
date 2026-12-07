package pl.training.payments.adapters.persistence.mongo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import pl.training.payments.application.CardModifiedConcurrentlyException;
import pl.training.payments.application.CardRepository;
import pl.training.payments.application.CardRepositoryContractTest;
import pl.training.payments.domain.TransactionType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@DataMongoTest
@ActiveProfiles("mongo")
@Testcontainers
@Import({MongoCardRepositoryAdapter.class, MongoCardMapper.class})
class MongoCardRepositoryContractIT extends CardRepositoryContractTest {

    @Container
    @ServiceConnection
    static MongoDBContainer mongo = new MongoDBContainer("mongo:9");

    @Autowired
    private MongoCardRepositoryAdapter adapter;
    @Autowired
    private MongoCardRepository mongoRepository;
    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void beforeEach() {
        mongoRepository.deleteAll();
    }

    @Override
    protected CardRepository repository() {
        return adapter;
    }

    @Test
    void stale_card_cannot_be_saved() {
        var card = adapter.save(card("3333000033330001"));
        var first = adapter.findByNumber(card.getNumber()).orElseThrow();
        var second = adapter.findByNumber(card.getNumber()).orElseThrow();

        first.registerTransaction(transaction("10", TransactionType.INFLOW));
        adapter.save(first);
        second.registerTransaction(transaction("20", TransactionType.INFLOW));

        assertThatThrownBy(() -> adapter.save(second)).isInstanceOf(CardModifiedConcurrentlyException.class);
    }

    @Test
    void card_number_is_unique() {
        adapter.save(card("3333000033330002"));

        assertThatThrownBy(() -> adapter.save(card("3333000033330002"))).isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void transactions_are_aggregated_by_type() {
        var card = card("3333000033330003");
        card.registerTransaction(transaction("100", TransactionType.INFLOW));
        card.registerTransaction(transaction("40", TransactionType.PAYMENT));
        card.registerTransaction(transaction("60", TransactionType.INFLOW));
        adapter.save(card);

        var aggregation = newAggregation(
                unwind("transactions"),
                group("transactions.type").sum("transactions.amount").as("total").count().as("count"),
                sort(Sort.Direction.ASC, "_id"));
        var totals = mongoTemplate.aggregate(aggregation, CardDocument.class, MongoExamples.TransactionTypeTotal.class).getMappedResults();

        assertThat(totals).extracting(MongoExamples.TransactionTypeTotal::type, total -> total.total().intValueExact(), MongoExamples.TransactionTypeTotal::count)
                .containsExactly(tuple("INFLOW", 160, 2L), tuple("PAYMENT", 40, 1L));
    }

}
