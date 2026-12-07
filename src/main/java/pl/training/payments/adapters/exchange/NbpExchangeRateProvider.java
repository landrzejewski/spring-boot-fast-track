package pl.training.payments.adapters.exchange;

import org.springframework.web.client.RestClientException;
import pl.training.common.annotations.Adapter;
import pl.training.payments.application.ExchangeRateProvider;
import pl.training.payments.application.ExchangeRateUnavailableException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

@Adapter
class NbpExchangeRateProvider implements ExchangeRateProvider {

    private static final Currency PLN = Currency.getInstance("PLN");
    private static final int RATE_SCALE = 6;

    private final NbpClient nbpClient;

    NbpExchangeRateProvider(final NbpClient nbpClient) {
        this.nbpClient = nbpClient;
    }

    @Override
    public BigDecimal getExchangeRate(final Currency from, final Currency to) {
        return priceInPln(from).divide(priceInPln(to), RATE_SCALE, RoundingMode.HALF_EVEN);
    }

    private BigDecimal priceInPln(final Currency currency) {
        if (PLN.equals(currency)) {
            return BigDecimal.ONE;
        }
        try {
            var rates = nbpClient.getRates(currency.getCurrencyCode()).rates();
            if (rates == null || rates.isEmpty()) {
                throw new ExchangeRateUnavailableException(currency.getCurrencyCode(), null);
            }
            return rates.getFirst().mid();
        } catch (RestClientException exception) {
            throw new ExchangeRateUnavailableException(currency.getCurrencyCode(), exception);
        }
    }

}
