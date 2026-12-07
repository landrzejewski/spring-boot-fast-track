package pl.training.payments.application;

import pl.training.payments.domain.TransactionId;

public interface AddTransactionUseCase {

    TransactionId handle(AddTransactionCommand command);

}
