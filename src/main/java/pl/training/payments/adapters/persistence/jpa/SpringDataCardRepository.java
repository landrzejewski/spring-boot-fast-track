package pl.training.payments.adapters.persistence.jpa;

import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

interface SpringDataCardRepository extends JpaRepository<CardEntity, String>, JpaSpecificationExecutor<CardEntity>,
        SpringDataCardRepositoryExtensions {

    @EntityGraph(CardEntity.WITH_TRANSACTIONS)
    // @EntityGraph(attributePaths = "transactions")
    Optional<CardEntity> findByNumber(String number);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    @Query("select c from Card c where c.number = :number")
    Optional<CardEntity> findForUpdate(@Param("number") String number);

    List<CardEntity> findByCurrencyCode(String currencyCode, Sort sort);

    List<CardEntity> findByCurrencyCode(String currencyCode, Limit limit);

    Slice<CardEntity> findByExpirationAfter(LocalDate date, Pageable pageable);

    <T> List<T> findByCurrencyCode(String currencyCode, Class<T> type);

    Window<CardEntity> findFirst2ByCurrencyCodeOrderByNumber(String currencyCode, ScrollPosition position);

    @Query("select new pl.training.payments.adapters.persistence.jpa.CardSummary(c.number, c.expiration, c.balance, c.currencyCode) from Card c order by c.number")
    List<CardSummary> findSummaries();

    @Query("select c.number as number, c.expiration as expiration from Card c order by c.number")
    Stream<CardProjection> streamProjections();

    @NativeQuery("""
            select c.number as number, count(t.id) as transactionsCount
            from cards c left join transactions t on t.card_id = c.id
            group by c.number order by c.number""")
    List<CardStatistics> findStatistics();

    @Query("select c from #{#entityName} c where c.currencyCode = :currencyCode and c.balance >= :minBalance order by c.number")
    List<CardEntity> findWithBalanceAtLeast(@Param("currencyCode") String currencyCode, @Param("minBalance") BigDecimal minBalance);

    @Async
    @Query("select c.number from Card c order by c.number")
    CompletableFuture<List<String>> findAllNumbersAsync();

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update Card c set c.expiration = :expiration where c.number = :number")
    int updateExpiration(@Param("number") String number, @Param("expiration") LocalDate expiration);

}
