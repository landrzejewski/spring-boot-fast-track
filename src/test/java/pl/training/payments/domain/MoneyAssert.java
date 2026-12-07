package pl.training.payments.domain;

import org.assertj.core.api.AbstractAssert;

import java.math.BigDecimal;
import java.util.Currency;

public final class MoneyAssert extends AbstractAssert<MoneyAssert, Money> {

    private MoneyAssert(final Money actual) {
        super(actual, MoneyAssert.class);
    }

    public static MoneyAssert assertThat(final Money actual) {
        return new MoneyAssert(actual);
    }

    public MoneyAssert hasAmount(final String amount) {
        isNotNull();
        if (actual.amount().compareTo(new BigDecimal(amount)) != 0) {
            failWithMessage("Expected amount <%s> but was <%s>", amount, actual.amount());
        }
        return this;
    }

    public MoneyAssert hasCurrency(final String currencyCode) {
        isNotNull();
        if (!actual.currency().equals(Currency.getInstance(currencyCode))) {
            failWithMessage("Expected currency <%s> but was <%s>", currencyCode, actual.currency());
        }
        return this;
    }

    public MoneyAssert isZero() {
        return hasAmount("0");
    }

}
