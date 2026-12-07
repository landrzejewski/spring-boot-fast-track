package pl.training.payments.adapters.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.training.payments.application.GetCardBalanceInCurrencyUseCase;
import pl.training.payments.domain.CardNumber;

import java.util.Currency;

@Tag(name = "Cards")
@RestController
class GetCardBalanceRestController {

    private final GetCardBalanceInCurrencyUseCase getCardBalanceUseCase;
    private final CardRestMapper mapper;

    GetCardBalanceRestController(final GetCardBalanceInCurrencyUseCase getCardBalanceUseCase, final CardRestMapper mapper) {
        this.getCardBalanceUseCase = getCardBalanceUseCase;
        this.mapper = mapper;
    }

    @Operation(summary = "Saldo karty przeliczone na inną walutę (kursy NBP)")
    @GetMapping("api/cards/{number:\\d{16,19}}/balance")
    MoneyResponse getBalance(@PathVariable final CardNumber number,
                             @RequestParam(defaultValue = "PLN") @Pattern(regexp = "[A-Z]{3}") final String currency) {
        var balance = getCardBalanceUseCase.handle(number, Currency.getInstance(currency));
        return mapper.toResponse(balance);
    }

}
