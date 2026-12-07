package pl.training.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {

    private static final String NEW_CARD = """
            {"currencyCode": "PLN"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void api_request_without_token_is_rejected() throws Exception {
        mockMvc.perform(get("/api/cards"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void browser_is_redirected_to_login() throws Exception {
        mockMvc.perform(get("/index.html").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void request_with_jwt_is_authenticated() throws Exception {
        mockMvc.perform(get("/api/users/me").with(jwt().jwt(token -> token.claim("preferred_username", "jan"))
                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorities").value(hasItem("ROLE_ADMIN")));
    }

    @Test
    void method_security_uses_roles_from_token() throws Exception {
        mockMvc.perform(post("/api/cards").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER")))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_CARD))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/cards").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_CARD))
                .andExpect(status().isCreated());
    }

    @Test
    void user_logged_in_with_oidc_sees_index_page() throws Exception {
        mockMvc.perform(get("/index.html").with(oidcLogin()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Menu")));
    }

    @Test
    void health_is_public_and_mappings_require_admin() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/actuator/mappings").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden());
    }

}
