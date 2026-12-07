package pl.training.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class KeycloakAuthoritiesTest {

    private static final Map<String, Object> REALM_ACCESS = Map.of("roles", List.of("ROLE_ADMIN", "offline_access", "uma_authorization"));

    @Test
    void realm_roles_are_extracted_from_access_token() {
        var jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .claim("realm_access", REALM_ACCESS)
                .build();

        assertThat(new KeycloakAuthoritiesConverter().convert(jwt)).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    void token_without_realm_roles_has_no_authorities() {
        var jwt = Jwt.withTokenValue("token").header("alg", "RS256").claim("sub", "jan").build();

        assertThat(new KeycloakAuthoritiesConverter().convert(jwt)).isEmpty();
    }

    @Test
    void realm_roles_are_mapped_for_oidc_login() {
        var idToken = new OidcIdToken("token", Instant.now(), Instant.now().plusSeconds(60),
                Map.of("sub", "jan", "realm_access", REALM_ACCESS));
        Set<GrantedAuthority> authorities = Set.of(new OidcUserAuthority(idToken), new SimpleGrantedAuthority("SCOPE_openid"));

        assertThat(new KeycloakAuthoritiesMapper().mapAuthorities(authorities)).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMIN");
    }

}
