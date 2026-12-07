package pl.training.payments.adapters;

import org.springframework.stereotype.Repository;
import pl.training.common.PageSpec;
import pl.training.common.ResultPage;
import pl.training.common.annotations.Lock;
import pl.training.payments.application.CardRepository;
import pl.training.payments.domain.Card;
import pl.training.payments.domain.CardNumber;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static pl.training.common.annotations.Lock.LockType.READ;
import static pl.training.common.annotations.Lock.LockType.WRITE;

@Repository
public class HashMapCardRepository implements CardRepository {

    private final Map<CardNumber, Card> data = new HashMap<>();

    @Lock(WRITE)
    @Override
    public Card save(final Card card) {
        data.put(card.getNumber(), card);
        return card;
    }

    @Lock(READ)
    @Override
    public ResultPage<Card> findAll(final PageSpec pageSpec) {
        var cards = new ArrayList<>(data.values());
        cards.sort(Comparator.comparing(card -> card.getNumber().value()));
        var startIndex = Math.min(pageSpec.index() * pageSpec.size(), cards.size());
        var endIndex = Math.min(startIndex + pageSpec.size(), cards.size());
        var content = cards.subList(startIndex, endIndex);
        var totalPages = (int) Math.ceil((double) cards.size() / pageSpec.size());
        return new ResultPage<>(content, pageSpec, totalPages);
    }

    @Lock(READ)
    @Override
    public Optional<Card> findByNumber(final CardNumber cardNumber) {
        return Optional.ofNullable(data.get(cardNumber));
    }

}
