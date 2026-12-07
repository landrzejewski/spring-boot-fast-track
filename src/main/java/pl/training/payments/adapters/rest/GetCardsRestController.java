package pl.training.payments.adapters.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.training.common.PageSpec;
import pl.training.payments.application.GetCardsUseCase;

@Tag(name = "Cards")
@RestController
class GetCardsRestController {

    private final GetCardsUseCase getCardsUseCase;
    private final CardRestMapper mapper;

    GetCardsRestController(final GetCardsUseCase getCardsUseCase, final CardRestMapper mapper) {
        this.getCardsUseCase = getCardsUseCase;
        this.mapper = mapper;
    }

    @Operation(summary = "Lista kart (stronicowana: pageIndex, pageSize)")
    @GetMapping("api/cards")
    PageResponse<CardResponse> getCards(@Parameter(hidden = true) final PageSpec pageSpec) {
        var resultPage = getCardsUseCase.handle(pageSpec);
        return mapper.toResponse(resultPage);
    }

}
