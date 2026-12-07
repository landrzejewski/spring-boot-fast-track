package pl.training.payments.adapters.persistence.jpa;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.training.payments.adapters.persistence.jpa.SearchCriteria.Matcher.EQUAL;
import static pl.training.payments.adapters.persistence.jpa.SearchCriteria.Matcher.START_WITH;

@DataJpaTest
@Import(JpaConfiguration.class)
class SpringDataCardRepositoryTest {

    private static final LocalDate EXPIRATION = LocalDate.now().plusYears(1);

    @Autowired
    private SpringDataCardRepository repository;
    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void beforeEach() {
        var card = card("1000000000000001", "PLN", "100.00");
        card.getTransactions().add(new TransactionEntity(UUID.randomUUID().toString(), ZonedDateTime.now(), new BigDecimal("100.00"), "PLN", "INFLOW"));
        repository.save(card);
        repository.save(card("1000000000000002", "PLN", "50.00"));
        repository.save(card("2000000000000003", "EUR", "0.00"));
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void schema_is_created_by_flyway_migrations() {
        var migrations = entityManager.createNativeQuery("select count(*) from \"flyway_schema_history\" where \"type\" = 'SQL' and \"success\" = true").getSingleResult();

        assertThat(((Number) migrations).intValue()).isEqualTo(3);
    }

    @Test
    void entity_graph_loads_transactions_together_with_card() {
        var card = repository.findByNumber("1000000000000001").orElseThrow();

        assertThat(entityManager.getEntityManagerFactory().getPersistenceUnitUtil().isLoaded(card, "transactions")).isTrue();
        assertThat(card.getTransactions()).hasSize(1);
    }

    @Test
    void named_query_is_used_by_repository_fragment() {
        assertThat(repository.findByNumberUsingNamedQuery("1000000000000002")).extracting(CardEntity::getNumber)
                .containsExactly("1000000000000002");
    }

    @Test
    void special_parameters_sort_limit_and_pageable() {
        assertThat(repository.findByCurrencyCode("PLN", Sort.by("balance").ascending())).extracting(CardEntity::getNumber)
                .containsExactly("1000000000000002", "1000000000000001");
        assertThat(repository.findByCurrencyCode("PLN", Limit.of(1))).hasSize(1);
        var slice = repository.findByExpirationAfter(LocalDate.now(), PageRequest.of(0, 2, Sort.by("number")));
        assertThat(slice.getContent()).hasSize(2);
        assertThat(slice.hasNext()).isTrue();
    }

    @Test
    void dynamic_projections() {
        assertThat(repository.findByCurrencyCode("EUR", CardSummary.class))
                .containsExactly(new CardSummary("2000000000000003", EXPIRATION, new BigDecimal("0.00"), "EUR"));
        assertThat(repository.findByCurrencyCode("EUR", CardProjection.class)).extracting(CardProjection::getInfo)
                .containsExactly("2000000000000003 (valid until " + EXPIRATION + ")");
    }

    @Test
    void keyset_scrolling_returns_consecutive_windows() {
        var first = repository.findFirst2ByCurrencyCodeOrderByNumber("PLN", ScrollPosition.keyset());
        var second = repository.findFirst2ByCurrencyCodeOrderByNumber("PLN", first.positionAt(0));

        assertThat(first.getContent()).extracting(CardEntity::getNumber).containsExactly("1000000000000001", "1000000000000002");
        assertThat(second.getContent()).extracting(CardEntity::getNumber).containsExactly("1000000000000002");
    }

    @Test
    void query_methods_with_jpql_native_sql_and_spel() {
        assertThat(repository.findSummaries()).hasSize(3);
        try (var projections = repository.streamProjections()) {
            assertThat(projections.map(CardProjection::getNumber)).hasSize(3);
        }
        assertThat(repository.findStatistics()).extracting(CardStatistics::getNumber, CardStatistics::getTransactionsCount)
                .contains(org.assertj.core.groups.Tuple.tuple("1000000000000001", 1L));
        assertThat(repository.findWithBalanceAtLeast("PLN", new BigDecimal("60"))).extracting(CardEntity::getNumber)
                .containsExactly("1000000000000001");
    }

    @Test
    void query_by_example_and_specification() {
        var probe = new CardEntity(null, null, null, "EUR");
        var matcher = ExampleMatcher.matching().withIgnoreNullValues().withIgnorePaths("balance", "version", "transactions");
        assertThat(repository.findAll(Example.of(probe, matcher))).extracting(CardEntity::getNumber).containsExactly("2000000000000003");

        var specification = new CardSpecification(Set.of(new SearchCriteria("currencyCode", "PLN", EQUAL),
                new SearchCriteria("number", "10", START_WITH)));
        assertThat(repository.findAll(specification)).hasSize(2);
    }

    @Test
    void auditing_fills_creation_and_modification_dates() {
        var card = repository.findByNumber("1000000000000001").orElseThrow();

        assertThat(card.getCreatedAt()).isNotNull();
        assertThat(card.getUpdatedAt()).isNotNull();
    }

    @Test
    void modifying_query_updates_rows_directly() {
        var newExpiration = EXPIRATION.plusYears(2);

        assertThat(repository.updateExpiration("1000000000000001", newExpiration)).isEqualTo(1);
        assertThat(repository.findByNumber("1000000000000001").orElseThrow().getExpiration()).isEqualTo(newExpiration);
    }

    private CardEntity card(final String number, final String currencyCode, final String balance) {
        var card = new CardEntity(UUID.randomUUID().toString(), number, EXPIRATION, currencyCode);
        card.setBalance(new BigDecimal(balance));
        return card;
    }

}
