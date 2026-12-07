package pl.training.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.client.OAuth2LoginConfigurer;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.client.RestClient;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

import static org.springframework.security.config.Customizer.withDefaults;

@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
@Configuration
public class SecurityConfiguration {

    @Bean
    public CorsConfiguration corsConfiguration() {
        var corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOrigins(List.of("https://training.pl"));
        corsConfig.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        corsConfig.setAllowedHeaders(List.of("*"));
        corsConfig.setAllowCredentials(true);
        return corsConfig;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(final HttpSecurity httpSecurity, final RestClient.Builder restClientBuilder) {
        return httpSecurity
                .csrf(config -> config.ignoringRequestMatchers("/api/**"))
                .cors(config -> config.configurationSource(request -> corsConfiguration()))
                .oauth2ResourceServer(config -> config.jwt(withDefaults()))
                .oauth2Login(config -> config.userInfoEndpoint(this::userInfoCustomizer))
                .exceptionHandling(config -> config
                        .defaultAuthenticationEntryPointFor(new BearerTokenAuthenticationEntryPoint(), requestMatcherBuilder().matcher("/api/**"))
                )
                .authorizeHttpRequests(config -> config
                        .requestMatchers(HttpMethod.GET, "/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers("/actuator/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .logout(config -> config
                        .logoutRequestMatcher(requestMatcherBuilder().matcher("/logout.html"))
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .addLogoutHandler(new KeycloakLogoutHandler(restClientBuilder.build()))
                )
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtConfigurer() {
        var jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(new KeycloakAuthoritiesConverter());
        jwtConverter.setPrincipalClaimName("preferred_username");
        return jwtConverter;
    }

    // Client scopes -> Client scope details (roles) -> Mapper details -> Add to userinfo on realm-roles (set enabled) (Keycloak Admin console)
    private void userInfoCustomizer(OAuth2LoginConfigurer<HttpSecurity>.UserInfoEndpointConfig userInfoEndpointConfig) {
        userInfoEndpointConfig.userAuthoritiesMapper(new KeycloakAuthoritiesMapper());
        // userInfoEndpointConfig.userAuthoritiesMapper(new DefaultAuthoritiesMapper());
    }

    @Bean
    PathPatternRequestMatcher.Builder requestMatcherBuilder() {
        return PathPatternRequestMatcher.withDefaults();
    }

}
