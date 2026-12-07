package pl.training.payments.application;

import org.springframework.stereotype.Service;
import pl.training.payments.domain.CardNumber;

@Service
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
