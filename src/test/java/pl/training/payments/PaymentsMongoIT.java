package pl.training.payments;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import pl.training.TestcontainersConfiguration;
import pl.training.payments.application.*;
import pl.training.payments.domain.Money;

import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static pl.training.payments.domain.TransactionType.INFLOW;
import static pl.training.payments.domain.TransactionType.PAYMENT;

@SpringBootTest
@ActiveProfiles("mongo")
@Import(TestcontainersConfiguration.class)
class PaymentsMongoIT {

    @Autowired
    private AddCardUseCase addCard;
    @Autowired
    private AddTransactionUseCase addTransaction;
    @Autowired
    private GetCardUseCase getCard;
    @Autowired
    private CardRepository cardRepository;

    @Test
    void use_cases_work_with_mongodb_adapter() {
        var number = addCard.handle(new AddCardCommand(Currency.getInstance("PLN")));
        addTransaction.handle(new AddTransactionCommand(number, Money.of("300", "PLN"), INFLOW));
        addTransaction.handle(new AddTransactionCommand(number, Money.of("120", "PLN"), PAYMENT));

        assertThat(cardRepository.getClass().getSimpleName()).contains("Mongo");
        assertThat(getCard.handle(number).balance()).isEqualTo(Money.of("180", "PLN"));
        assertThat(getCard.handle(number).transactionsCount()).isEqualTo(2);
    }

}
