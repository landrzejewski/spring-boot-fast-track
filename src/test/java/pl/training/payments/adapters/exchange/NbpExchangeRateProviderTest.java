package pl.training.payments.adapters.exchange;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import pl.training.payments.application.ExchangeRateUnavailableException;

import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class NbpExchangeRateProviderTest {

    private static final Currency PLN = Currency.getInstance("PLN");
    private static final Currency EUR = Currency.getInstance("EUR");
    private static final Currency USD = Currency.getInstance("USD");

    private final RestClient.Builder restClientBuilder = RestClient.builder().baseUrl("https://api.nbp.pl");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
    private final NbpClient nbpClient = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClientBuilder.build()))
            .build()
            .createClient(NbpClient.class);
    private final NbpExchangeRateProvider provider = new NbpExchangeRateProvider(nbpClient);

    @Test
    void rate_to_pln_is_taken_directly_from_nbp() {
        expectRate("EUR", "4.4490");

        assertThat(provider.getExchangeRate(EUR, PLN)).isEqualByComparingTo("4.449");
        server.verify();
    }

    @Test
    void cross_rate_is_calculated_through_pln() {
        expectRate("EUR", "4.4000");
        expectRate("USD", "4.0000");

        assertThat(provider.getExchangeRate(EUR, USD)).isEqualByComparingTo("1.1");
    }

    @Test
    void missing_rate_is_translated_to_application_exception() {
        server.expect(requestTo("https://api.nbp.pl/api/exchangerates/rates/a/XAU")).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> provider.getExchangeRate(Currency.getInstance("XAU"), PLN))
                .isInstanceOf(ExchangeRateUnavailableException.class);
    }

    private void expectRate(final String currencyCode, final String mid) {
        server.expect(requestTo("https://api.nbp.pl/api/exchangerates/rates/a/" + currencyCode))
                .andRespond(withSuccess("""
                        {"table": "A", "code": "%s", "rates": [{"no": "1/A/NBP/2026", "effectiveDate": "2026-12-04", "mid": %s}]}
                        """.formatted(currencyCode, mid), MediaType.APPLICATION_JSON));
    }

}
