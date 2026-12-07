package pl.training.payments.adapters.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import pl.training.common.validation.Extended;
import pl.training.payments.application.AddTransactionUseCase;
import pl.training.payments.domain.CardNumber;

import static pl.training.common.web.LocationUri.fromRequest;

@Tag(name = "Transactions")
@RestController
class AddTransactionRestController {

    private final AddTransactionUseCase addTransactionUseCase;
    private final CardRestMapper mapper;

    AddTransactionRestController(final AddTransactionUseCase addTransactionUseCase, final CardRestMapper mapper) {
        this.addTransactionUseCase = addTransactionUseCase;
        this.mapper = mapper;
    }

    @Operation(summary = "Rejestruje wpłatę (IN) albo płatność (OUT)")
    @ApiResponse(responseCode = "201", description = "Transakcja zarejestrowana")
    @ApiResponse(responseCode = "404", description = "Karta nie istnieje")
    @ApiResponse(responseCode = "422", description = "Transakcja odrzucona przez domenę (np. brak środków)")
    @PreAuthorize("hasRole('DEVELOPERS')")
    @PostMapping("api/cards/{number:\\d{16,19}}/transactions")
    ResponseEntity<TransactionIdResponse> addTransaction(@PathVariable final CardNumber number,
                                                         @Validated(Extended.class) @RequestBody final AddTransactionRequest request) {
        var transactionId = addTransactionUseCase.handle(mapper.toCommand(number, request));
        var id = transactionId.value().toString();
        return ResponseEntity.created(fromRequest(id)).body(new TransactionIdResponse(id));
    }

    /*@ExceptionHandler(CardNotFoundException.class)
    ResponseEntity<ProblemDetail> onCardNotFound(final CardNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Card not found"));
    }*/

}
