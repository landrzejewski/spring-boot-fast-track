package pl.training.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class TimeBasedAuthorizationManagerTest {

    private static final RequestAuthorizationContext CONTEXT = new RequestAuthorizationContext(new MockHttpServletRequest());

    @Test
    void access_is_granted_during_working_hours() {
        var manager = new TimeBasedAuthorizationManager(clockAt("2026-12-07T10:00:00Z"), 6, 22);

        assertThat(manager.authorize(this::authenticatedUser, CONTEXT).isGranted()).isTrue();
    }

    @Test
    void access_is_denied_outside_working_hours() {
        var manager = new TimeBasedAuthorizationManager(clockAt("2026-12-07T23:30:00Z"), 6, 22);

        assertThat(manager.authorize(this::authenticatedUser, CONTEXT).isGranted()).isFalse();
    }

    private TestingAuthenticationToken authenticatedUser() {
        return new TestingAuthenticationToken("jan", "123", "ROLE_ADMIN");
    }

    private Clock clockAt(final String instant) {
        return Clock.fixed(Instant.parse(instant), ZoneOffset.UTC);
    }

}
