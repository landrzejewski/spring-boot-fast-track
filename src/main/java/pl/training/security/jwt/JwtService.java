package pl.training.security.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;

@Service
public class JwtService {

    private static final String ISSUER = "https://localhost:8080";
    private static final String USER_CLAIM = "user";
    private static final String ROLES_CLAIM = "roles";
    private static final long EXPIRATION_PERIOD = 3600;

    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtService(@Value("${payments.security.jwt.secret}") final String secret) {
        algorithm = Algorithm.HMAC256(secret);
        verifier = JWT.require(algorithm)
                .withIssuer(ISSUER)
                .build();
    }

    public String createToken(final JwtPrincipal jwtPrincipal) {
        return JWT.create()
                .withIssuer(ISSUER)
                .withClaim(USER_CLAIM, jwtPrincipal.username())
                .withClaim(ROLES_CLAIM, jwtPrincipal.roles().stream().toList())
                .withExpiresAt(Instant.now().plusSeconds(EXPIRATION_PERIOD))
                .sign(algorithm);
    }

    public Optional<JwtPrincipal> verify(final String token) {
        try {
            var jwt = verifier.verify(token);
            var username = jwt.getClaim(USER_CLAIM).asString();
            var roles = jwt.getClaim(ROLES_CLAIM).asList(String.class);
            return Optional.of(new JwtPrincipal(username, new HashSet<>(roles)));
        } catch (JWTVerificationException jwtVerificationException) {
            return Optional.empty();
        }
    }

}
