package pl.training.payments.adapters.rest;

import org.springframework.stereotype.Component;
import pl.training.common.ResultPage;
import pl.training.payments.application.AddCardCommand;
import pl.training.payments.application.AddTransactionCommand;
import pl.training.payments.application.CardView;
import pl.training.payments.application.TransactionAdded;
import pl.training.payments.domain.CardNumber;
import pl.training.payments.domain.Money;
import pl.training.payments.domain.TransactionType;

import java.util.Currency;

// Mapowanie na granicy adaptera: DTO <-> komendy / modele wyjściowe
@Component
class CardRestMapper {

    AddCardCommand toCommand(final AddCardRequest request) {
        return new AddCardCommand(Currency.getInstance(request.currencyCode()));
    }

    AddTransactionCommand toCommand(final CardNumber cardNumber, final AddTransactionRequest request) {
        var value = new Money(request.amount(), Currency.getInstance(request.currencyCode()));
        return new AddTransactionCommand(cardNumber, value, toDomain(request.type()));
    }

    private TransactionType toDomain(final TransactionTypeDto type) {
        return switch (type) {
            case IN -> TransactionType.INFLOW;
            case OUT -> TransactionType.PAYMENT;
        };
    }

    CardResponse toResponse(final CardView cardView) {
        var balance = cardView.balance();
        return new CardResponse(cardView.number(), cardView.expiration(), balance.amount(),
                balance.currency().getCurrencyCode(), cardView.transactionsCount());
    }

    CardResponseV2 toResponseV2(final CardView cardView) {
        return new CardResponseV2(cardView.number(), cardView.expiration(), toResponse(cardView.balance()), cardView.transactionsCount());
    }

    MoneyResponse toResponse(final Money money) {
        return new MoneyResponse(money.amount(), money.currency().getCurrencyCode());
    }

    PageResponse<CardResponse> toResponse(final ResultPage<CardView> page) {
        var content = page.content().stream().map(this::toResponse).toList();
        return new PageResponse<>(content, page.pageSpec().index(), page.pageSpec().size(), page.totalPages());
    }

    TransactionEventResponse toResponse(final TransactionAdded event) {
        return new TransactionEventResponse(event.cardNumber(), event.transactionId(), event.type(), event.amount(),
                event.currencyCode(), event.timestamp());
    }

}
