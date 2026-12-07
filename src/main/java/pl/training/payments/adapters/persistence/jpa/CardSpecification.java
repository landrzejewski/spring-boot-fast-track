package pl.training.payments.adapters.persistence.jpa;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;

class CardSpecification implements Specification<CardEntity> {

    private final Set<SearchCriteria> searchCriteria;

    CardSpecification(final Set<SearchCriteria> searchCriteria) {
        this.searchCriteria = searchCriteria;
    }

    @Override
    public Predicate toPredicate(final Root<CardEntity> root, final CriteriaQuery<?> query, final CriteriaBuilder builder) {
        var predicates = searchCriteria.stream()
                .map(criteria -> toPredicate(criteria, root, builder))
                .toArray(Predicate[]::new);
        return builder.and(predicates);
    }

    private Predicate toPredicate(final SearchCriteria criteria, final Root<CardEntity> root, final CriteriaBuilder builder) {
        var property = root.<String>get(criteria.propertyName());
        var value = criteria.value();
        return switch (criteria.matcher()) {
            case EQUAL -> builder.equal(property, value);
            case NOT_EQUAL -> builder.notEqual(property, value);
            case START_WITH -> builder.like(property, value + "%");
        };
    }

}
