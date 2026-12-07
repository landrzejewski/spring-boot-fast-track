package pl.training.payments.adapters.persistence.jpa;

import java.util.List;

interface SpringDataCardRepositoryExtensions {

    List<CardEntity> findByNumberUsingNamedQuery(String number);

}
