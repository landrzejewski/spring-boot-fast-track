package pl.training.payments.adapters;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import pl.training.common.annotations.Generator;
import pl.training.payments.application.CardNumberGenerator;
import pl.training.payments.domain.CardNumber;

import java.security.SecureRandom;
import java.util.stream.Collectors;

@Primary
@Generator("random")
public class RandomCardNumberGenerator implements CardNumberGenerator {

    private final SecureRandom random = new SecureRandom();
    private final int length;

    public RandomCardNumberGenerator(@Value("${payments.card-number-length:16}") final int length) {
        this.length = length;
    }

    @Override
    public CardNumber getNext() {
        var number = random.ints(length, 0, 10)
                .mapToObj(Integer::toString)
                .collect(Collectors.joining());
        return new CardNumber(number);
    }

}
