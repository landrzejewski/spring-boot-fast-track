package pl.training.payments.adapters.persistence.jpa;

record SearchCriteria(String propertyName, Object value, Matcher matcher) {

    enum Matcher {

        EQUAL, NOT_EQUAL, START_WITH

    }

}
