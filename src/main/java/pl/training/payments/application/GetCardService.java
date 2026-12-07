package pl.training.payments.application;

import pl.training.common.annotations.Cacheable;
import pl.training.common.annotations.MinLength;
import pl.training.payments.domain.CardNumber;

public class GetCardService implements GetCardUseCase {

    private final CardRepository cardRepository;

    public GetCardService(final CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    @Cacheable(value = "cards", size = 10)
    @Override
    public CardView handle(final CardNumber cardNumber) {
        return cardRepository.findByNumber(cardNumber)
                .map(CardView::from)
                .orElseThrow(CardNotFoundException::new);
    }

    @Override
    public CardView handle(@MinLength(16) final String cardNumber) {
        return handle(new CardNumber(cardNumber));
    }

}
