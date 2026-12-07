package pl.training.payments.application;

import pl.training.payments.domain.CardNumber;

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

}
