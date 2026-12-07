package pl.training.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.ldap.embedded.base-dn=dc=example,dc=org",
        "spring.ldap.embedded.ldif=classpath:ldap/users.ldif",
        "spring.ldap.embedded.port=33389",
        "spring.ldap.embedded.credential.username=cn=admin,dc=example,dc=org",
        "spring.ldap.embedded.credential.password=admin",
        "payments.security.ldap.url=ldap://localhost:33389"
})
@AutoConfigureMockMvc
class SecurityTest {

    private static final String NEW_CARD = """
            {"currencyCode": "PLN"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonymous_request_is_rejected() throws Exception {
        mockMvc.perform(get("/api/cards"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void user_is_authenticated_with_ldap_bind() throws Exception {
        mockMvc.perform(get("/api/users/me").with(httpBasic("ala", "ala123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dn").value("uid=ala,ou=people"))
                .andExpect(jsonPath("$.authorities").value(hasItems("ROLE_ADMINS", "ROLE_DEVELOPERS")));
    }

    @Test
    void wrong_password_is_rejected() throws Exception {
        mockMvc.perform(get("/api/cards").with(httpBasic("jan", "wrong")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void roles_come_from_ldap_groups() throws Exception {
        var response = mockMvc.perform(post("/api/cards").with(httpBasic("ala", "ala123"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_CARD))
                .andExpect(status().isCreated())
                .andReturn().getResponse();
        var location = response.getHeader("Location");

        mockMvc.perform(post("/api/cards").with(httpBasic("jan", "jan123"))
                        .contentType(MediaType.APPLICATION_JSON).content(NEW_CARD))
                .andExpect(status().isForbidden());
        mockMvc.perform(post(location + "/transactions").with(httpBasic("jan", "jan123"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"type": "IN", "amount": 100, "currencyCode": "PLN"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void actuator_mappings_require_admins_group() throws Exception {
        mockMvc.perform(get("/actuator/mappings").with(httpBasic("jan", "jan123")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/actuator/mappings").with(httpBasic("ala", "ala123")))
                .andExpect(status().isOk());
    }

}
