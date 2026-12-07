package pl.training.payments.application;

import pl.training.payments.domain.CardNumber;

public interface GetCardUseCase {

    CardView handle(CardNumber cardNumber);

    CardView handle(String cardNumber);

}
