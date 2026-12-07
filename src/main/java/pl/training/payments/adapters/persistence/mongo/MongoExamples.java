package pl.training.payments.adapters.persistence.mongo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.data.annotation.Id;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

@Component
@Profile("demo & mongo")
@Order(2)
class MongoExamples implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(MongoExamples.class);

    private final MongoTemplate mongoTemplate;

    MongoExamples(final MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(final ApplicationArguments args) {
        var query = query(where("currencyCode").is("PLN").and("balance").gte(BigDecimal.ZERO))
                .with(Sort.by("number"));
        var cards = mongoTemplate.find(query, CardDocument.class).stream().map(CardDocument::getNumber).toList();
        LOGGER.info("Query + Criteria: {}", cards);

        var aggregation = newAggregation(
                unwind("transactions"),
                group("transactions.type").sum("transactions.amount").as("total").count().as("count"),
                sort(Sort.Direction.ASC, "_id"));
        var totals = mongoTemplate.aggregate(aggregation, CardDocument.class, TransactionTypeTotal.class).getMappedResults();
        LOGGER.info("Aggregation: {}", totals);
    }

    record TransactionTypeTotal(@Id String type, BigDecimal total, long count) {
    }

}
