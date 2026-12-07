package pl.training.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pl.training.security.jwt.JwtPrincipal;
import pl.training.security.jwt.JwtService;

import java.util.Set;

@Component
public class SecurityInitializer implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(SecurityInitializer.class);

    private final JpaUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public SecurityInitializer(final JpaUserRepository userRepository, final PasswordEncoder passwordEncoder, final JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public void run(final ApplicationArguments args) {
        createUser("jan", "123", "ROLE_ADMIN");
        createUser("ala", "123", "ROLE_USER");
        var token = jwtService.createToken(new JwtPrincipal("jan", Set.of("ROLE_ADMIN")));
        LOGGER.info("JWT token for jan: {}", token);
    }

    private void createUser(final String name, final String password, final String roles) {
        if (userRepository.findByName(name).isEmpty()) {
            var user = new UserEntity();
            user.setName(name);
            user.setPassword(passwordEncoder.encode(password));
            user.setEnabled(true);
            user.setVerified(true);
            user.setRoles(roles);
            userRepository.save(user);
        }
    }

}
