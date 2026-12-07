package pl.training.payments.adapters.persistence.mongo;

import org.springframework.stereotype.Component;
import pl.training.payments.domain.*;

import java.time.ZoneId;
import java.util.Currency;
import java.util.UUID;

@Component
class MongoCardMapper {

    private static final ZoneId ZONE = ZoneId.systemDefault();

    Card toDomain(final CardDocument document) {
        var transactions = document.getTransactions().stream()
                .map(this::toDomain)
                .toList();
        return Card.restore(new CardId(UUID.fromString(document.getId())), new CardNumber(document.getNumber()),
                document.getExpiration(), Currency.getInstance(document.getCurrencyCode()), transactions);
    }

    private Transaction toDomain(final TransactionDocument document) {
        var value = new Money(document.amount(), Currency.getInstance(document.currencyCode()));
        return new Transaction(new TransactionId(UUID.fromString(document.id())), document.timestamp().atZone(ZONE),
                value, TransactionType.valueOf(document.type()));
    }

    CardDocument toDocument(final Card card, final Long version) {
        var transactions = card.getTransactions().stream()
                .map(this::toDocument)
                .toList();
        return new CardDocument(card.getId().value().toString(), card.getNumber().value(), card.getExpiration(),
                card.getCurrency().getCurrencyCode(), card.getBalance().amount(), version, transactions);
    }

    private TransactionDocument toDocument(final Transaction transaction) {
        var value = transaction.value();
        return new TransactionDocument(transaction.id().value().toString(), transaction.timestamp().toInstant(), value.amount(),
                value.currency().getCurrencyCode(), transaction.type().name());
    }

}
