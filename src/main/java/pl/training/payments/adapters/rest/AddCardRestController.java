package pl.training.payments.adapters.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import pl.training.payments.application.AddCardUseCase;

import static pl.training.common.web.LocationUri.fromRequest;

@Tag(name = "Cards")
@RestController
class AddCardRestController {

    private final AddCardUseCase addCardUseCase;
    private final CardRestMapper mapper;

    AddCardRestController(final AddCardUseCase addCardUseCase, final CardRestMapper mapper) {
        this.addCardUseCase = addCardUseCase;
        this.mapper = mapper;
    }

    @Operation(summary = "Wydaje nową kartę")
    @ApiResponse(responseCode = "201", description = "Karta utworzona, nagłówek Location wskazuje jej adres")
    @ApiResponse(responseCode = "400", description = "Niepoprawne żądanie")
    // @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    // @PreAuthorize("!#request.currencyCode().equals('EUR')")
    // @PostAuthorize("returnObject.statusCode.value() == 201")
    // @Secured("ROLE_MANAGER")
    // @RolesAllowed("MANAGER")
    @PreAuthorize("hasRole('ADMINS')")
    @PostMapping("api/cards")
    ResponseEntity<CardNumberResponse> addCard(@Valid @RequestBody final AddCardRequest request) {
        var cardNumber = addCardUseCase.handle(mapper.toCommand(request));
        var locationUri = fromRequest(cardNumber.value());
        return ResponseEntity.created(locationUri).body(new CardNumberResponse(cardNumber.value()));
    }

}
