package pl.training.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalTime;
import java.util.function.Supplier;

@Component
public class TimeBasedAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    private final Clock clock;
    private final int fromHour;
    private final int toHour;

    public TimeBasedAuthorizationManager(final Clock clock,
                                         @Value("${payments.security.working-hours.from}") final int fromHour,
                                         @Value("${payments.security.working-hours.to}") final int toHour) {
        this.clock = clock;
        this.fromHour = fromHour;
        this.toHour = toHour;
    }

    @Override
    public AuthorizationResult authorize(final Supplier<? extends Authentication> authenticationSupplier, final RequestAuthorizationContext context) {
        var authentication = authenticationSupplier.get();
        var authenticated = authentication != null && authentication.isAuthenticated();
        var hour = LocalTime.now(clock).getHour();
        var workHours = hour >= fromHour && hour < toHour;
        return new AuthorizationDecision(authenticated && workHours);
    }

}
