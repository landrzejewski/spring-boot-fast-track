package pl.training.payments.adapters.persistence.jpa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pl.training.payments.application.*;
import pl.training.payments.domain.Money;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Currency;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static pl.training.payments.domain.TransactionType.INFLOW;

@SpringBootTest
class AsyncAndConcurrencyTest {

    @Autowired
    private SpringDataCardRepository repository;
    @Autowired
    private AddCardUseCase addCard;
    @Autowired
    private AddTransactionUseCase addTransaction;
    @Autowired
    private GetCardUseCase getCard;

    @Test
    void async_query_completes_in_background() {
        var number = addCard.handle(new AddCardCommand(Currency.getInstance("PLN"))).value();

        var numbers = repository.findAllNumbersAsync();

        await().atMost(Duration.ofSeconds(5)).until(numbers::isDone);
        assertThat(numbers.join()).contains(number);
    }

    @Test
    void concurrent_transactions_do_not_lose_updates() {
        var number = addCard.handle(new AddCardCommand(Currency.getInstance("PLN")));
        var succeeded = new AtomicInteger();
        var rejected = new AtomicInteger();
        var futures = new ArrayList<CompletableFuture<Void>>();
        try (var executor = Executors.newFixedThreadPool(4)) {
            for (int i = 0; i < 8; i++) {
                futures.add(CompletableFuture.runAsync(() -> {
                    try {
                        addTransaction.handle(new AddTransactionCommand(number, Money.of("10", "PLN"), INFLOW));
                        succeeded.incrementAndGet();
                    } catch (CardModifiedConcurrentlyException exception) {
                        rejected.incrementAndGet();
                    }
                }, executor));
            }
        }

        await().atMost(Duration.ofSeconds(10)).until(() -> futures.stream().allMatch(CompletableFuture::isDone));
        assertThat(succeeded.get() + rejected.get()).isEqualTo(8);
        assertThat(getCard.handle(number).balance()).isEqualTo(Money.of(String.valueOf(10 * succeeded.get()), "PLN"));
        assertThat(getCard.handle(number).transactionsCount()).isEqualTo(succeeded.get());
    }

}
