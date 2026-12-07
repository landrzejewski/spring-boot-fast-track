package pl.training.payments.adapters.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import pl.training.payments.application.CardNotFoundException;
import pl.training.payments.application.CardView;
import pl.training.payments.application.GetCardUseCase;
import pl.training.payments.domain.CardNumber;
import pl.training.payments.domain.Money;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@WebMvcTest(GetCardRestController.class)
@Import(CardRestMapper.class)
@WithMockUser
class GetCardRestControllerTesterTest {

    private static final String NUMBER = "1111222233334444";

    @Autowired
    private MockMvcTester mockMvc;
    @MockitoBean
    private GetCardUseCase getCardUseCase;

    @Test
    void card_is_returned_as_json() {
        given(getCardUseCase.handle(new CardNumber(NUMBER)))
                .willReturn(new CardView(NUMBER, LocalDate.of(2030, 1, 1), Money.of("12.50", "PLN"), 1));

        assertThat(mockMvc.get().uri("/api/cards/{number}", NUMBER).header("API-Version", "2.0"))
                .hasStatusOk()
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .bodyJson()
                .hasPathSatisfying("$.balance.amount", amount -> assertThat(amount).asNumber().isEqualTo(12.5))
                .extractingPath("$.balance.currencyCode").isEqualTo("PLN");
    }

    @Test
    void missing_card_is_reported_as_problem_details() {
        given(getCardUseCase.handle(any(CardNumber.class))).willThrow(new CardNotFoundException());

        assertThat(mockMvc.get().uri("/api/cards/{number}", NUMBER).header("Accept-Language", "pl"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson()
                .extractingPath("$.detail").isEqualTo("Nie znaleziono karty");
    }

    @Test
    void path_not_matching_card_number_pattern_is_not_routed() {
        assertThat(mockMvc.get().uri("/api/cards/{number}", "123")).hasStatus(HttpStatus.NOT_FOUND);
    }

}
