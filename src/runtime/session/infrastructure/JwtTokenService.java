package runtime.session.infrastructure;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import runtime.session.domain.TokenGenerator;
import runtime.session.domain.TokenVerifier;
import runtime.session.domain.exception.NotAuthenticatedException;
import runtime.session.domain.partofsession.SessionId;
import runtime.session.domain.partofsession.SessionPlayerId;
import runtime.session.domain.partofsession.SessionToken;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Objects;

public class JwtTokenService implements TokenGenerator, TokenVerifier {

    private static final int MIN_SECRET_BYTES = 32; // 256 bits pour HS256

    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtTokenService(String secret) {
        Objects.requireNonNull(secret, "jwt secret must not be null");
        if (secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalArgumentException(
                    "jwt secret must be at least " + MIN_SECRET_BYTES + " bytes");
        }
        this.algorithm = Algorithm.HMAC256(secret);
        // impose HS256 : un jeton signé autrement (ou "alg: none") est refusé
        this.verifier = JWT.require(algorithm).build();
    }

    @Override
    public SessionToken generate(SessionId sessionId, SessionPlayerId playerId, Instant issuedAt) {
        Objects.requireNonNull(sessionId, "sessionId must not be null");
        Objects.requireNonNull(playerId, "playerId must not be null");
        Objects.requireNonNull(issuedAt, "issuedAt must not be null");

        String jwt = JWT.create()
                .withSubject(playerId.value())
                .withJWTId(sessionId.value())
                .withIssuedAt(Date.from(issuedAt))
                .sign(algorithm);
        return new SessionToken(jwt);
    }

    @Override
    public SessionPlayerId verify(SessionToken token) {
        if (token == null) {
            throw new NotAuthenticatedException();
        }

        try {
            DecodedJWT decoded = verifier.verify(token.value());
            String subject = decoded.getSubject();
            String sessionId = decoded.getId();
            if (subject == null || subject.isBlank()
                    || sessionId == null || sessionId.isBlank()
                    || decoded.getIssuedAt() == null) {
                throw new NotAuthenticatedException();
            }
            return new SessionPlayerId(subject);
        } catch (JWTVerificationException e) {
            throw new NotAuthenticatedException();
        }
    }
}
