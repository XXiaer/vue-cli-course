package course;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Component;

@Component
public class JwtUtils {
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
    private static final String ISSUER = "vue-cli-course";
    private static final String USER_ID = "userId";

    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final int expiresDays;

    public JwtUtils(JwtConfig config) {
        byte[] secret = config.getSecret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32 || config.getExpiresDays() <= 0) {
            throw new IllegalArgumentException("Set COURSE_JWT_SECRET to at least 32 bytes and use a positive JWT lifetime");
        }
        algorithm = Algorithm.HMAC256(secret);
        verifier = JWT.require(algorithm).withIssuer(ISSUER).withClaimPresence(USER_ID)
                .withClaimPresence("exp").build();
        expiresDays = config.getExpiresDays();
    }

    public String createToken(UserDto user) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(user.getName())
                .withClaim(USER_ID, user.getId())
                .withIssuedAt(now)
                .withExpiresAt(now.plus(expiresDays, ChronoUnit.DAYS))
                .sign(algorithm);
    }

    public Long getUserId(String token) {
        DecodedJWT jwt = verifier.verify(token);
        return jwt.getClaim(USER_ID).asLong();
    }
}
