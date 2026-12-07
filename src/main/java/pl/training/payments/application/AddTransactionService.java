package pl.training.payments.application;

import pl.training.common.annotations.Atomic;
import pl.training.common.annotations.Loggable;
import pl.training.common.annotations.Retry;
import pl.training.common.annotations.Timer;
import pl.training.payments.domain.Card;
import pl.training.payments.domain.Transaction;
import pl.training.payments.domain.TransactionId;
import pl.training.payments.domain.TransactionRegistered;

public class AddTransactionService implements AddTransactionUseCase {

    private final DateTimeProvider dateTimeProvider;
    private final TransactionEventPublisher eventPublisher;
    private final CardRepository cardRepository;

    public AddTransactionService(final DateTimeProvider dateTimeProvider, final TransactionEventPublisher eventPublisher,
                                 final CardRepository cardRepository) {
        this.dateTimeProvider = dateTimeProvider;
        this.eventPublisher = eventPublisher;
        this.cardRepository = cardRepository;
    }

    // konflikt współbieżnej modyfikacji karty -> ponów cały use case w nowej transakcji
    @Loggable
    @Retry(on = CardModifiedConcurrentlyException.class)
    @Atomic
    @Timer
    @Override
    public TransactionId handle(final AddTransactionCommand command) {
        var card = findCard(command);
        var transaction = new Transaction(new TransactionId(), dateTimeProvider.getZonedDateTime(), command.value(), command.type());
        card.registerTransaction(transaction);
        cardRepository.save(card);
        card.pullEvents().forEach(this::publish);
        return transaction.id();
    }

    private Card findCard(final AddTransactionCommand command) {
        return cardRepository.findByNumber(command.cardNumber())
                .orElseThrow(CardNotFoundException::new);
    }

    private void publish(final TransactionRegistered event) {
        var transaction = event.transaction();
        eventPublisher.publish(new TransactionAdded(
                event.cardNumber().value(),
                transaction.id().value().toString(),
                transaction.type().name(),
                transaction.value().amount(),
                transaction.value().currency().getCurrencyCode(),
                transaction.timestamp()
        ));
    }

}

/*public class AddTransactionService {

    private static final Logger LOGGER = Logger.getLogger(AddTransactionService.class.getName());

    private final DateTimeProvider dateTimeProvider = new SystemDateTimeProvider();
    private final TransactionEventPublisher eventPublisher = new ConsoleTransactionEventPublisher();
    private final CardRepository cardRepository = new HashMapCardRepository();

    public TransactionId handle(final AddTransactionCommand command) {
        LOGGER.info("----------------------------- Transaction start -----------------------------");
        try {
            var card = cardRepository.findByNumber(command.cardNumber()).orElseThrow(CardNotFoundException::new);
            var transaction = new Transaction(new TransactionId(), dateTimeProvider.getZonedDateTime(), command.value(), command.type());
            card.registerTransaction(transaction);
            cardRepository.save(card);
            card.pullEvents().forEach(event -> eventPublisher.publish(...));
            LOGGER.info("Transaction on card %s successfully completed".formatted(command.cardNumber().value()));
            return transaction.id();
        } catch (RuntimeException exception) {
            LOGGER.info("Transaction on card %s failed with exception: %s"
                    .formatted(command.cardNumber().value(), exception.getClass().getSimpleName()));
            throw exception;
        } finally {
            LOGGER.info("------------------------------ Transaction end ------------------------------\n");
        }
    }

}
*/
