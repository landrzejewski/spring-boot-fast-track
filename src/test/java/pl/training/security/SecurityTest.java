package pl.training.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.training.security.jwt.JwtPrincipal;
import pl.training.security.jwt.JwtService;

import java.util.Set;

import static org.hamcrest.Matchers.hasItem;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"payments.security.working-hours.from=0", "payments.security.working-hours.to=24"})
@AutoConfigureMockMvc
class SecurityTest {

    private static final String NEW_CARD = """
            {"currencyCode": "PLN"}
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;

    @Test
    void anonymous_request_is_rejected() throws Exception {
        mockMvc.perform(get("/api/cards"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void user_is_authenticated_with_basic_auth() throws Exception {
        mockMvc.perform(get("/api/users/me").with(httpBasic("jan", "123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("jan"))
                .andExpect(jsonPath("$.authorities").value(hasItem("ROLE_ADMIN")));
    }

    @Test
    void wrong_password_is_rejected() throws Exception {
        mockMvc.perform(get("/api/cards").with(httpBasic("jan", "wrong")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void user_is_authenticated_with_jwt() throws Exception {
        var token = jwtService.createToken(new JwtPrincipal("jan", Set.of("ROLE_ADMIN")));

        mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authenticationType").value("JwtAuthentication"));
    }

    @Test
    void invalid_jwt_is_rejected() throws Exception {
        mockMvc.perform(get("/api/cards").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void client_is_authenticated_with_api_key() throws Exception {
        mockMvc.perform(get("/api/cards").header("Authorization", "API_KEY 00001"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/cards").header("Authorization", "API_KEY 99999"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void method_security_allows_only_admin_to_add_card() throws Exception {
        mockMvc.perform(post("/api/cards").with(httpBasic("ala", "123")).contentType(MediaType.APPLICATION_JSON).content(NEW_CARD))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/cards").with(httpBasic("jan", "123")).contentType(MediaType.APPLICATION_JSON).content(NEW_CARD))
                .andExpect(status().isCreated());
    }

    @Test
    void health_is_public_and_mappings_require_admin() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/actuator/mappings").with(httpBasic("ala", "123")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/actuator/mappings").with(httpBasic("jan", "123")))
                .andExpect(status().isOk());
    }

    @Test
    void login_page_is_available() throws Exception {
        mockMvc.perform(get("/login.html"))
                .andExpect(status().isOk());
    }

}
