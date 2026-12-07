package pl.training.payments.adapters.exchange;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.math.BigDecimal;
import java.util.List;

@HttpExchange(url = "/api/exchangerates/rates/a", accept = MediaType.APPLICATION_JSON_VALUE)
interface NbpClient {

    @GetExchange("/{currencyCode}")
    NbpRates getRates(@PathVariable String currencyCode);

    record NbpRates(String code, List<Rate> rates) {

        record Rate(String effectiveDate, BigDecimal mid) {
        }

    }

}
