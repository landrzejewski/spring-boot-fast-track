package pl.training.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("payments.security.ldap")
public record LdapProperties(
        String url,
        String base,
        String managerDn,
        String managerPassword) {

    public String providerUrl() {
        return url + "/" + base;
    }
}