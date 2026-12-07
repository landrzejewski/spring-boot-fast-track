package pl.training.payments.application;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Service;
import pl.training.payments.domain.Card;
import pl.training.payments.domain.CardId;
import pl.training.payments.domain.CardNumber;

@Service
public class AddCardService implements AddCardUseCase {

    private static final int CARD_VALIDITY_IN_YEARS = 1;

    private final CardNumberGenerator cardNumberGenerator;
    private final DateTimeProvider dateTimeProvider;
    private final CardRepository cardRepository;

    public AddCardService(
            // @Qualifier("sequence") final CardNumberGenerator cardNumberGenerator,
            // @Generator("sequence") final CardNumberGenerator cardNumberGenerator,
            // final CardNumberGenerator sequence,
            final CardNumberGenerator cardNumberGenerator,
            final DateTimeProvider dateTimeProvider,
            final CardRepository cardRepository) {
        this.cardNumberGenerator = cardNumberGenerator;
        this.dateTimeProvider = dateTimeProvider;
        this.cardRepository = cardRepository;
    }

    @PostConstruct
    public void init() {
        System.out.println("Initializing AddCardService");
    }

    @PreDestroy
    public void destroy() {
        System.out.println("Destroying AddCardService");
    }

    @Override
    public CardNumber handle(final AddCardCommand command) {
        var expiration = dateTimeProvider.getZonedDateTime().toLocalDate().plusYears(CARD_VALIDITY_IN_YEARS);
        var card = new Card(new CardId(), cardNumberGenerator.getNext(), expiration, command.currency());
        return cardRepository.save(card).getNumber();
    }

}
