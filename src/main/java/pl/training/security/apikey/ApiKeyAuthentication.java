package pl.training.security.apikey;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class ApiKeyAuthentication implements Authentication {

    private final String apiKey;
    private final Collection<? extends GrantedAuthority> authorities;

    public ApiKeyAuthentication(final Collection<? extends GrantedAuthority> authorities, final String apiKey) {
        this.authorities = authorities;
        this.apiKey = apiKey;
    }

    public ApiKeyAuthentication(final String apiKey) {
        this(null, apiKey);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities != null ? Collections.unmodifiableCollection(authorities) : List.of();
    }

    @Override
    public Object getCredentials() {
        return apiKey;
    }

    public String getApiKey() {
        return apiKey;
    }

    @Override
    public Object getDetails() {
        return "";
    }

    @Override
    public Object getPrincipal() {
        return getName();
    }

    @Override
    public boolean isAuthenticated() {
        return authorities != null;
    }

    @Override
    public void setAuthenticated(final boolean isAuthenticated) throws IllegalArgumentException {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public String getName() {
        return "apikey";
    }

}
