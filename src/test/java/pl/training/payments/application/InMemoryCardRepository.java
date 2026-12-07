package pl.training.payments.application;

import pl.training.common.PageSpec;
import pl.training.common.ResultPage;
import pl.training.payments.domain.Card;
import pl.training.payments.domain.CardNumber;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

// Fake portu wyjściowego - test warstwy aplikacji nie zależy od adapterów
public final class InMemoryCardRepository implements CardRepository {

    private final Map<CardNumber, Card> cards = new HashMap<>();

    @Override
    public Optional<Card> findByNumber(final CardNumber cardNumber) {
        return Optional.ofNullable(cards.get(cardNumber));
    }

    @Override
    public ResultPage<Card> findAll(final PageSpec pageSpec) {
        var content = cards.values().stream()
                .sorted(Comparator.comparing(card -> card.getNumber().value()))
                .skip((long) pageSpec.index() * pageSpec.size())
                .limit(pageSpec.size())
                .toList();
        var totalPages = (int) Math.ceil((double) cards.size() / pageSpec.size());
        return new ResultPage<>(content, pageSpec, totalPages);
    }

    @Override
    public Card save(final Card card) {
        cards.put(card.getNumber(), card);
        return card;
    }

}
