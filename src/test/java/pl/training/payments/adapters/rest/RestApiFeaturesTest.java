package pl.training.payments.adapters.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.training.common.PageSpec;
import pl.training.common.ResultPage;
import pl.training.common.web.CorrelationIdFilter;
import pl.training.payments.application.*;
import pl.training.payments.domain.CardNumber;
import pl.training.payments.domain.Money;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WithMockUser
@WebMvcTest({AddCardRestController.class, AddTransactionRestController.class, GetCardRestController.class,
        GetCardsRestController.class, GetCardBalanceRestController.class})
@Import(CardRestMapper.class)
class RestApiFeaturesTest {

    private static final String NUMBER = "1111222233334444";
    private static final CardView CARD = new CardView(NUMBER, LocalDate.of(2030, 1, 1), Money.of("150.50", "PLN"), 3);

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private AddCardUseCase addCardUseCase;
    @MockitoBean
    private AddTransactionUseCase addTransactionUseCase;
    @MockitoBean
    private GetCardUseCase getCardUseCase;
    @MockitoBean
    private GetCardsUseCase getCardsUseCase;
    @MockitoBean
    private GetCardBalanceInCurrencyUseCase getCardBalanceUseCase;

    @Test
    void api_version_header_selects_representation() throws Exception {
        when(getCardUseCase.handle(new CardNumber(NUMBER))).thenReturn(CARD);

        mockMvc.perform(get("/api/cards/" + NUMBER))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(150.50))
                .andExpect(jsonPath("$.currencyCode").value("PLN"));
        mockMvc.perform(get("/api/cards/" + NUMBER).header("API-Version", "2.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance.amount").value(150.50))
                .andExpect(jsonPath("$.balance.currencyCode").value("PLN"));
    }

    @Test
    void page_spec_is_resolved_from_request_parameters() throws Exception {
        when(getCardsUseCase.handle(any())).thenReturn(new ResultPage<>(List.of(CARD), new PageSpec(2, 5), 3));

        mockMvc.perform(get("/api/cards").param("pageIndex", "2").param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].number").value(NUMBER))
                .andExpect(jsonPath("$.totalPages").value(3));

        verify(getCardsUseCase).handle(new PageSpec(2, 5));
    }

    @Test
    void too_large_page_is_rejected() throws Exception {
        mockMvc.perform(get("/api/cards").param("pageSize", "1000"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        verifyNoInteractions(getCardsUseCase);
    }

    @Test
    void invalid_body_is_reported_with_field_errors() throws Exception {
        mockMvc.perform(post("/api/cards").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"currencyCode": "pln"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("currencyCode"));
    }

    @Test
    void custom_constraint_in_validation_group_uses_localized_message() throws Exception {
        mockMvc.perform(post("/api/cards/" + NUMBER + "/transactions").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .header("Accept-Language", "pl")
                        .content("""
                                {"type": "IN", "amount": 20000, "currencyCode": "PLN"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Niepoprawna treść żądania"))
                .andExpect(jsonPath("$.errors[0].field").value("amount"))
                .andExpect(jsonPath("$.errors[0].message").value("wartość poza zakresem"));

        verifyNoInteractions(addTransactionUseCase);
    }

    @Test
    void base_group_constraints_are_checked_together_with_extended_group() throws Exception {
        mockMvc.perform(post("/api/cards/" + NUMBER + "/transactions").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"amount": 100, "currencyCode": "PLN"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("type"));
    }

    @Test
    void request_parameter_is_validated() throws Exception {
        mockMvc.perform(get("/api/cards/" + NUMBER + "/balance").param("currency", "eur").header("Accept-Language", "pl"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Niepoprawne parametry żądania"))
                .andExpect(jsonPath("$.errors[0].field").value("currency"));

        verifyNoInteractions(getCardBalanceUseCase);
    }

    @Test
    void balance_is_returned_in_requested_currency() throws Exception {
        when(getCardBalanceUseCase.handle(new CardNumber(NUMBER), Currency.getInstance("EUR"))).thenReturn(Money.of("35.10", "EUR"));

        mockMvc.perform(get("/api/cards/" + NUMBER + "/balance").param("currency", "EUR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(35.10))
                .andExpect(jsonPath("$.currencyCode").value("EUR"));
    }

    @Test
    void unavailable_exchange_rate_is_reported_as_service_unavailable() throws Exception {
        when(getCardBalanceUseCase.handle(any(), any())).thenThrow(new ExchangeRateUnavailableException("XYZ", null));

        mockMvc.perform(get("/api/cards/" + NUMBER + "/balance").param("currency", "USD"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void correlation_id_is_propagated_or_generated() throws Exception {
        when(getCardUseCase.handle(any(CardNumber.class))).thenReturn(CARD);

        mockMvc.perform(get("/api/cards/" + NUMBER).header(CorrelationIdFilter.HEADER, "request-1"))
                .andExpect(header().string(CorrelationIdFilter.HEADER, "request-1"));
        mockMvc.perform(get("/api/cards/" + NUMBER))
                .andExpect(header().string(CorrelationIdFilter.HEADER, not(emptyOrNullString())));
    }

}
