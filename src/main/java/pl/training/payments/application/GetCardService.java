package pl.training.payments.application;

import pl.training.common.annotations.Atomic;
import pl.training.common.annotations.MinLength;
import pl.training.payments.domain.CardNumber;

@Atomic(readOnly = true)
public class GetCardService implements GetCardUseCase {

    private final CardRepository cardRepository;

    public GetCardService(final CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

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
