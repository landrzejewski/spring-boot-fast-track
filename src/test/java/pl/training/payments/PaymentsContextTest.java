package pl.training.payments;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pl.training.payments.application.AddCardCommand;
import pl.training.payments.application.AddCardUseCase;
import pl.training.payments.application.GetCardUseCase;

import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class PaymentsContextTest {

    @Autowired
    private AddCardUseCase addCard;
    @Autowired
    private GetCardUseCase getCard;

    @Test
    void use_cases_are_wired_by_spring() {
        var cardNumber = addCard.handle(new AddCardCommand(Currency.getInstance("EUR")));

        assertThat(getCard.handle(cardNumber).balance().currency()).isEqualTo(Currency.getInstance("EUR"));
    }

}
