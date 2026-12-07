package pl.training.payments.application;

import pl.training.common.PageSpec;
import pl.training.common.ResultPage;

public class GetCardsService implements GetCardsUseCase {

    private final CardRepository cardRepository;

    public GetCardsService(final CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    @Override
    public ResultPage<CardView> handle(final PageSpec pageSpec) {
        return cardRepository.findAll(pageSpec).map(CardView::from);
    }

}
