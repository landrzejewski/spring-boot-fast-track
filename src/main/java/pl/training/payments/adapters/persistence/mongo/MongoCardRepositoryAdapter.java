package pl.training.payments.adapters.persistence.mongo;

import org.springframework.context.annotation.Profile;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import pl.training.common.PageSpec;
import pl.training.common.ResultPage;
import pl.training.common.annotations.Adapter;
import pl.training.payments.application.CardModifiedConcurrentlyException;
import pl.training.payments.application.CardRepository;
import pl.training.payments.domain.Card;
import pl.training.payments.domain.CardNumber;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

@Adapter
@Profile("mongo")
class MongoCardRepositoryAdapter implements CardRepository {

    private final MongoCardRepository repository;
    private final MongoCardMapper mapper;
    private final Map<Card, Long> versions = Collections.synchronizedMap(new WeakHashMap<>());

    MongoCardRepositoryAdapter(final MongoCardRepository repository, final MongoCardMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Card> findByNumber(final CardNumber cardNumber) {
        return repository.findByNumber(cardNumber.value()).map(this::toDomain);
    }

    @Override
    public ResultPage<Card> findAll(final PageSpec pageSpec) {
        var page = repository.findAll(PageRequest.of(pageSpec.index(), pageSpec.size(), Sort.by("number")));
        var cards = page.getContent().stream().map(this::toDomain).toList();
        return new ResultPage<>(cards, pageSpec, page.getTotalPages());
    }

    @Override
    public Card save(final Card card) {
        var document = mapper.toDocument(card, versions.get(card));
        try {
            return toDomain(repository.save(document));
        } catch (OptimisticLockingFailureException exception) {
            throw new CardModifiedConcurrentlyException(exception);
        }
    }

    private Card toDomain(final CardDocument document) {
        var card = mapper.toDomain(document);
        versions.put(card, document.getVersion());
        return card;
    }

}
