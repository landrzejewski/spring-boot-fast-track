package pl.training.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

public class KeycloakLogoutHandler implements LogoutHandler {

    private static final String LOGOUT_ENDPOINT = "/protocol/openid-connect/logout";
    private static final String ID_TOKEN_HINT = "id_token_hint";

    private final RestClient restClient;

    public KeycloakLogoutHandler(final RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public void logout(final HttpServletRequest request, final HttpServletResponse response, final Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof OidcUser user) {
            var endSessionEndpoint = user.getIssuer() + LOGOUT_ENDPOINT;
            var uri = UriComponentsBuilder
                    .fromUriString(endSessionEndpoint)
                    .queryParam(ID_TOKEN_HINT, user.getIdToken().getTokenValue())
                    .build()
                    .toUri();
            restClient.get().uri(uri).retrieve().toBodilessEntity();
        }
    }

}
