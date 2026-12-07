package pl.training.payments.adapters.persistence.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Profile("demo & !mongo")
@Order(3)
class JdbcExamples implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(JdbcExamples.class);

    private final JdbcClient jdbcClient;

    JdbcExamples(final JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public void run(final ApplicationArguments args) {
        var statistics = jdbcClient.sql("""
                        select currency_code, count(*) as cards, sum(balance) as total
                        from cards
                        where balance >= :minBalance
                        group by currency_code
                        order by currency_code""")
                .param("minBalance", BigDecimal.ZERO)
                .query(CurrencyStatistics.class)
                .list();
        LOGGER.info("JdbcClient: {}", statistics);
        var cardsCount = jdbcClient.sql("select count(*) from cards").query(Long.class).single();
        LOGGER.info("JdbcClient: cards count {}", cardsCount);
    }

    record CurrencyStatistics(String currencyCode, long cards, BigDecimal total) {
    }

}
