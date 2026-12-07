package pl.training.payments.adapters;

import org.springframework.beans.factory.annotation.Value;
import pl.training.common.annotations.Generator;
import pl.training.payments.application.CardNumberGenerator;
import pl.training.payments.domain.CardNumber;

@Generator("sequence")
public class SequentialCardNumberGenerator implements CardNumberGenerator {

    private final int length;

    private long counter;

    public SequentialCardNumberGenerator(@Value("${payments.card-number-length:16}") final int length) {
        if (length < 1) {
            throw new IllegalArgumentException("Length must be greater than zero");
        }
        this.length = length;
    }

    @Override
    public synchronized CardNumber getNext() {
        var number = String.format("%0" + length + "d", ++counter);
        return new CardNumber(number);
    }

}
