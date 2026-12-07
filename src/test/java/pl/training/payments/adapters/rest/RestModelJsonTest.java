package pl.training.payments.adapters.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@JsonTest
class RestModelJsonTest {

    @Autowired
    private JacksonTester<CardResponseV2> cardResponse;
    @Autowired
    private JacksonTester<AddTransactionRequest> transactionRequest;

    @Test
    void card_response_is_serialized_with_nested_balance_and_iso_date() throws Exception {
        var response = new CardResponseV2("1111222233334444", LocalDate.of(2030, 1, 1),
                new MoneyResponse(new BigDecimal("12.50"), "PLN"), 2);

        var json = cardResponse.write(response);

        assertThat(json).extractingJsonPathStringValue("$.expiration").isEqualTo("2030-01-01");
        assertThat(json).extractingJsonPathNumberValue("$.balance.amount").isEqualTo(12.50);
        assertThat(json).extractingJsonPathStringValue("$.balance.currencyCode").isEqualTo("PLN");
    }

    @Test
    void transaction_request_is_deserialized() throws Exception {
        var request = transactionRequest.parseObject("""
                {"type": "OUT", "amount": 100.25, "currencyCode": "PLN"}
                """);

        assertThat(request.type()).isEqualTo(TransactionTypeDto.OUT);
        assertThat(request.amount()).isEqualByComparingTo("100.25");
    }

}
