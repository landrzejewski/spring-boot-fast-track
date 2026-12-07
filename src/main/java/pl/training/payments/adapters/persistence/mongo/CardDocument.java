package pl.training.payments.adapters.persistence.mongo;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "cards")
class CardDocument {

    @Id
    private String id;
    @Indexed(unique = true)
    private String number;
    private LocalDate expiration;
    private String currencyCode;
    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal balance;
    @Version
    private Long version;
    private List<TransactionDocument> transactions = new ArrayList<>();

    protected CardDocument() {
    }

    CardDocument(final String id, final String number, final LocalDate expiration, final String currencyCode,
                 final BigDecimal balance, final Long version, final List<TransactionDocument> transactions) {
        this.id = id;
        this.number = number;
        this.expiration = expiration;
        this.currencyCode = currencyCode;
        this.balance = balance;
        this.version = version;
        this.transactions = transactions;
    }

    String getId() {
        return id;
    }

    String getNumber() {
        return number;
    }

    LocalDate getExpiration() {
        return expiration;
    }

    String getCurrencyCode() {
        return currencyCode;
    }

    BigDecimal getBalance() {
        return balance;
    }

    Long getVersion() {
        return version;
    }

    List<TransactionDocument> getTransactions() {
        return transactions;
    }

}
