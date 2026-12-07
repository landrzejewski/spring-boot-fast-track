package pl.training.payments.adapters.persistence.jpa;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pl.training.payments.application.AddCardCommand;
import pl.training.payments.application.AddCardUseCase;
import pl.training.payments.application.AddTransactionCommand;
import pl.training.payments.application.AddTransactionUseCase;
import pl.training.payments.domain.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Set;

import static org.springframework.data.domain.ExampleMatcher.GenericPropertyMatchers.startsWith;
import static pl.training.payments.adapters.persistence.jpa.SearchCriteria.Matcher.EQUAL;
import static pl.training.payments.adapters.persistence.jpa.SearchCriteria.Matcher.START_WITH;
import static pl.training.payments.domain.TransactionType.INFLOW;

@Component
@Profile("demo & !mongo")
@Order(2)
class JpaExamples implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(JpaExamples.class);

    private final SpringDataCardRepository repository;
    private final AddCardUseCase addCard;
    private final AddTransactionUseCase addTransaction;
    private final TransactionTemplate readOnlyTransaction;

    JpaExamples(final SpringDataCardRepository repository, final AddCardUseCase addCard, final AddTransactionUseCase addTransaction,
                final PlatformTransactionManager transactionManager) {
        this.repository = repository;
        this.addCard = addCard;
        this.addTransaction = addTransaction;
        this.readOnlyTransaction = new TransactionTemplate(transactionManager);
        this.readOnlyTransaction.setReadOnly(true);
    }

    @Override
    public void run(final ApplicationArguments args) {
        var number = createSampleData();
        readOnlyTransaction.executeWithoutResult(status -> runExamples(number));
    }

    private void runExamples(final String number) {
        log("Graf encji (karta + transakcje)", repository.findByNumber(number).map(card -> card + ", transactions: " + card.getTransactions().size()));
        log("Named query (fragment repozytorium)", repository.findByNumberUsingNamedQuery(number));
        log("Sort", repository.findByCurrencyCode("PLN", Sort.by("balance").descending()));
        log("Limit", repository.findByCurrencyCode("PLN", Limit.of(1)));
        var slice = repository.findByExpirationAfter(LocalDate.now(), PageRequest.of(0, 2, Sort.by("number")));
        log("Slice", slice.getContent() + ", hasNext: " + slice.hasNext());
        log("Projekcja dynamiczna (DTO)", repository.findByCurrencyCode("PLN", CardSummary.class));
        log("Projekcja dynamiczna (interfejs)", repository.findByCurrencyCode("PLN", CardProjection.class).stream().map(CardProjection::getInfo).toList());
        scroll();
        log("Constructor expression", repository.findSummaries());
        try (var projections = repository.streamProjections()) {
            log("Stream + projekcja interfejsowa", projections.map(CardProjection::getInfo).toList());
        }
        log("Zapytanie natywne", repository.findStatistics().stream().map(stats -> stats.getNumber() + ": " + stats.getTransactionsCount()).toList());
        log("SpEL #{#entityName}", repository.findWithBalanceAtLeast("PLN", new BigDecimal("100")));
        log("Zapytanie asynchroniczne", repository.findAllNumbersAsync().join());
        queryByExample();
        specification();
    }

    private String createSampleData() {
        var number = addCard.handle(new AddCardCommand(Currency.getInstance("PLN")));
        addTransaction.handle(new AddTransactionCommand(number, Money.of("500", "PLN"), INFLOW));
        addTransaction.handle(new AddTransactionCommand(addCard.handle(new AddCardCommand(Currency.getInstance("PLN"))), Money.of("50", "PLN"), INFLOW));
        addCard.handle(new AddCardCommand(Currency.getInstance("EUR")));
        return number.value();
    }

    private void scroll() {
        var window = repository.findFirst2ByCurrencyCodeOrderByNumber("PLN", ScrollPosition.keyset());
        while (!window.isEmpty()) {
            log("Okno (keyset scrolling)", window.getContent());
            if (!window.hasNext()) {
                break;
            }
            window = repository.findFirst2ByCurrencyCodeOrderByNumber("PLN", window.positionAt(window.size() - 1));
        }
    }

    private void queryByExample() {
        var probe = new CardEntity(null, null, null, "EUR");
        var matcher = ExampleMatcher.matching()
                .withIgnoreNullValues()
                .withIgnorePaths("balance", "version", "transactions")
                .withMatcher("currencyCode", startsWith().ignoreCase());
        log("Query by Example", repository.findAll(Example.of(probe, matcher)));
    }

    private void specification() {
        var searchCriteria = Set.of(
                new SearchCriteria("currencyCode", "PLN", EQUAL),
                new SearchCriteria("number", "", START_WITH));
        log("Specification", repository.findAll(new CardSpecification(searchCriteria)));
    }

    private void log(final String title, final Object result) {
        LOGGER.info("{}: {}", title, result);
    }

}
