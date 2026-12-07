package pl.training.payments.adapters.rest;

import org.springframework.core.convert.converter.Converter;
import pl.training.payments.domain.CardNumber;

class CardNumberConverter implements Converter<String, CardNumber> {

    @Override
    public CardNumber convert(final String source) {
        return new CardNumber(source);
    }

}
