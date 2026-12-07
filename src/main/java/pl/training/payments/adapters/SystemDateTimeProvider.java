package pl.training.payments.adapters;

import pl.training.common.annotations.Adapter;
import pl.training.payments.application.DateTimeProvider;

import java.time.ZonedDateTime;

// @Scope(SCOPE_PROTOTYPE)
// @Scope("prototype")
// @Component("timeProvider")
// @Service
// @Repository
// @Controller
// @Profile("dev")
@Adapter("timeProvider")
public class SystemDateTimeProvider implements DateTimeProvider {

    @Override
    public ZonedDateTime getZonedDateTime() {
        return ZonedDateTime.now();
    }

}
