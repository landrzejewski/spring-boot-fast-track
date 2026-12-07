package pl.training.payments.adapters.exchange;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration
@ImportHttpServices(group = "nbp", types = NbpClient.class)
class ExchangeClientsConfiguration {
}
