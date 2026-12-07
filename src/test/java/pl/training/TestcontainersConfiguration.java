package pl.training;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    public static final int LDAP_PORT = 3890;

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer("postgres:19-alpine");
    }

    @Bean
    @ServiceConnection
    MongoDBContainer mongoContainer() {
        return new MongoDBContainer("mongo:9");
    }

    @Bean
    GenericContainer<?> openLdapContainer() {
        return openLdap();
    }

    @Bean
    DynamicPropertyRegistrar ldapProperties(final GenericContainer<?> openLdapContainer) {
        return registry -> registry.add("payments.security.ldap.url",
                () -> "ldap://%s:%d".formatted(openLdapContainer.getHost(), openLdapContainer.getMappedPort(LDAP_PORT)));
    }

    @SuppressWarnings("resource")
    public static GenericContainer<?> openLdap() {
        return new GenericContainer<>("osixia/openldap:2.6.15")
                .withEnv("OPENLDAP_BOOTSTRAP_ORGANIZATION", "Demo")
                .withEnv("OPENLDAP_BOOTSTRAP_SUFFIX", "dc=example,dc=org")
                .withEnv("OPENLDAP_BOOTSTRAP_DATA_ROOT_PASSWORD_HASHED", "{SSHA}iGZHNf2Eykorh2IndRRws9oePyTWxPoE")
                .withCopyFileToContainer(MountableFile.forHostPath("ldif/50-bootstrap.ldif"),
                        "/container/services/openldap-bootstrap/assets/ldif/data/custom/50-bootstrap.ldif")
                .withExposedPorts(LDAP_PORT)
                .waitingFor(Wait.forListeningPort());
    }

}
