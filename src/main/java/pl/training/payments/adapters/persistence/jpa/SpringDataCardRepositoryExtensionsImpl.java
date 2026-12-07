package pl.training.payments.adapters.persistence.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

class SpringDataCardRepositoryExtensionsImpl implements SpringDataCardRepositoryExtensions {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<CardEntity> findByNumberUsingNamedQuery(final String number) {
        return entityManager.createNamedQuery(CardEntity.BY_NUMBER, CardEntity.class)
                .setParameter("number", number)
                .getResultList();
    }

}
