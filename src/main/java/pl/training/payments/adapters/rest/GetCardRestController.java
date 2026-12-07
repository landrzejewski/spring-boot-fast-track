package pl.training.payments.adapters.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import pl.training.payments.application.GetCardUseCase;
import pl.training.payments.domain.CardNumber;

@Tag(name = "Cards")
@RestController
class GetCardRestController {

    private final GetCardUseCase getCardUseCase;
    private final CardRestMapper mapper;

    GetCardRestController(final GetCardUseCase getCardUseCase, final CardRestMapper mapper) {
        this.getCardUseCase = getCardUseCase;
        this.mapper = mapper;
    }

    @Operation(summary = "Zwraca kartę (API 1.0)")
    @GetMapping(path = "api/cards/{number:\\d{16,19}}", version = "1.0")
    CardResponse getCard(@PathVariable final CardNumber number) {
        return mapper.toResponse(getCardUseCase.handle(number));
    }

    @Operation(summary = "Zwraca kartę (API 2.0 - saldo jako obiekt)")
    @GetMapping(path = "api/cards/{number:\\d{16,19}}", version = "2.0")
    CardResponseV2 getCardV2(@PathVariable final CardNumber number) {
        return mapper.toResponseV2(getCardUseCase.handle(number));
    }

}
