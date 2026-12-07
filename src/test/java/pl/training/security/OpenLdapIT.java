package pl.training.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import pl.training.TestcontainersConfiguration;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class OpenLdapIT {

    @Container
    static GenericContainer<?> openLdap = TestcontainersConfiguration.openLdap();

    @DynamicPropertySource
    static void ldapProperties(final DynamicPropertyRegistry registry) {
        registry.add("payments.security.ldap.url",
                () -> "ldap://%s:%d".formatted(openLdap.getHost(), openLdap.getMappedPort(TestcontainersConfiguration.LDAP_PORT)));
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void user_is_authenticated_against_real_openldap() throws Exception {
        mockMvc.perform(get("/api/users/me").with(httpBasic("ala", "ala123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorities").value(hasItems("ROLE_ADMINS", "ROLE_DEVELOPERS")));
    }

    @Test
    void wrong_password_is_rejected_by_openldap() throws Exception {
        mockMvc.perform(get("/api/users/me").with(httpBasic("jan", "wrong")))
                .andExpect(status().isUnauthorized());
    }

}
