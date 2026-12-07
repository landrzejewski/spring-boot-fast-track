package pl.training.payments.adapters.persistence.jpa;

import org.springframework.context.annotation.Profile;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.training.common.PageSpec;
import pl.training.common.ResultPage;
import pl.training.common.annotations.Adapter;
import pl.training.payments.application.CardModifiedConcurrentlyException;
import pl.training.payments.application.CardRepository;
import pl.training.payments.domain.Card;
import pl.training.payments.domain.CardNumber;

import java.util.Optional;

/*
 Adapter wyjściowy: implementuje port aplikacji z użyciem Spring Data JPA.
 MANDATORY - transakcję otwiera use case (@Atomic), adapter nigdy nie robi tego sam.
 */
@Adapter
@Profile("!mongo")
@Transactional(propagation = Propagation.MANDATORY)
class JpaCardRepositoryAdapter implements CardRepository {

    private final SpringDataCardRepository repository;
    private final JpaCardMapper mapper;

    JpaCardRepositoryAdapter(final SpringDataCardRepository repository, final JpaCardMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Card> findByNumber(final CardNumber cardNumber) {
        return repository.findByNumber(cardNumber.value()).map(mapper::toDomain);
    }

    @Override
    public ResultPage<Card> findAll(final PageSpec pageSpec) {
        var page = repository.findAll(PageRequest.of(pageSpec.index(), pageSpec.size(), Sort.by("number")));
        var cards = page.getContent().stream().map(mapper::toDomain).toList();
        return new ResultPage<>(cards, pageSpec, page.getTotalPages());
    }

    @Override
    public Card save(final Card card) {
        var entity = repository.findById(card.getId().value().toString())
                .map(existing -> {
                    mapper.update(existing, card);
                    return existing;
                })
                .orElseGet(() -> mapper.toNewEntity(card));
        try {
            // flush - konflikt wersji ujawnia się tutaj, więc możemy go przetłumaczyć na wyjątek portu
            return mapper.toDomain(repository.saveAndFlush(entity));
        } catch (OptimisticLockingFailureException exception) {
            throw new CardModifiedConcurrentlyException(exception);
        }
    }

}
