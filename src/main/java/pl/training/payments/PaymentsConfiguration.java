package pl.training.payments;

import pl.training.payments.adapters.*;
import pl.training.payments.application.*;

public class PaymentsConfiguration {

    private static final int CARD_NUMBER_LENGTH = 16;

    private final CardRepository cardRepository = new HashMapCardRepository();
    private final CardNumberGenerator cardNumberGenerator = new SequentialCardNumberGenerator(CARD_NUMBER_LENGTH);
    // private final CardNumberGenerator cardNumberGenerator = new RandomCardNumberGenerator(CARD_NUMBER_LENGTH);
    private final DateTimeProvider dateTimeProvider = new SystemDateTimeProvider();
    private final TransactionEventPublisher transactionEventPublisher = new ConsoleTransactionEventPublisher();

    public AddCardUseCase addCardUseCase() {
        return new AddCardService(cardNumberGenerator, dateTimeProvider, cardRepository);
    }

    public AddTransactionUseCase addTransactionUseCase() {
        return new AddTransactionService(dateTimeProvider, transactionEventPublisher, cardRepository);
        // return new AddTransactionLoggingProxy(new AddTransactionService(dateTimeProvider, transactionEventPublisher, cardRepository));
    }

    public GetCardUseCase getCardUseCase() {
        return new GetCardService(cardRepository);
    }

    public GetCardsUseCase getCardsUseCase() {
        return new GetCardsService(cardRepository);
    }

}
