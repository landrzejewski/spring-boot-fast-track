package pl.training.payments.application;

import pl.training.common.PageSpec;
import pl.training.common.ResultPage;

public interface GetCardsUseCase {

    ResultPage<CardView> handle(PageSpec pageSpec);

}
