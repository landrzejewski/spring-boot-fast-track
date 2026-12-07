package pl.training.payments.adapters.persistence.jpa;

interface CardStatistics {

    String getNumber();

    long getTransactionsCount();

}
