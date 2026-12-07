package pl.training.payments.application;

import pl.training.common.PageSpec;
import pl.training.common.ResultPage;
import pl.training.payments.domain.Card;
import pl.training.payments.domain.CardNumber;

import java.util.Optional;

// Port wyjściowy (driven port) - aplikacja definiuje, czego potrzebuje; implementację dostarcza adapter
public interface CardRepository {

    Optional<Card> findByNumber(CardNumber cardNumber);

    ResultPage<Card> findAll(PageSpec pageSpec);

    Card save(Card card);

}
