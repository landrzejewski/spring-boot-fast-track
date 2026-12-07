package pl.training.payments.adapters.persistence.jpa;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity(name = "Card")
@Table(name = "cards")
@NamedQuery(name = CardEntity.BY_NUMBER, query = "select c from Card c where c.number = :number")
@NamedEntityGraph(name = CardEntity.WITH_TRANSACTIONS, attributeNodes = @NamedAttributeNode("transactions"))
@EntityListeners(AuditingEntityListener.class)
public class CardEntity {

    static final String BY_NUMBER = "Card.byNumber";
    static final String WITH_TRANSACTIONS = "Card.withTransactions";

    @Id
    private String id;
    @Column(unique = true, nullable = false, length = 19)
    private String number;
    private LocalDate expiration;
    private String currencyCode;
    // zdenormalizowane saldo - wygodne do zapytań, a jego zmiana podbija wersję przy każdej transakcji
    private BigDecimal balance;
    @Version
    private long version;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id", nullable = false)
    @OrderBy("timestamp")
    private List<TransactionEntity> transactions = new ArrayList<>();
    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;

    protected CardEntity() {
    }

    CardEntity(final String id, final String number, final LocalDate expiration, final String currencyCode) {
        this.id = id;
        this.number = number;
        this.expiration = expiration;
        this.currencyCode = currencyCode;
        this.balance = BigDecimal.ZERO;
    }

    public String getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public LocalDate getExpiration() {
        return expiration;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    void setBalance(final BigDecimal balance) {
        this.balance = balance;
    }

    public long getVersion() {
        return version;
    }

    List<TransactionEntity> getTransactions() {
        return transactions;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return "Card[number=%s, expiration=%s, balance=%s %s]".formatted(number, expiration, balance, currencyCode);
    }

}
