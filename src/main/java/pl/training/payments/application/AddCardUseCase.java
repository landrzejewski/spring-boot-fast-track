package pl.training.payments.application;

import pl.training.payments.domain.CardNumber;

// Port wejściowy (driving port) - kontrakt, który aplikacja oferuje światu zewnętrznemu
public interface AddCardUseCase {

    CardNumber handle(AddCardCommand command);

}
