package runtime.session.infrastructure;

import runtime.session.domain.TokenVerifier;
import runtime.session.domain.exception.SessionException;
import runtime.session.domain.partofsession.SessionToken;
import runtime.shared.api.TokenAuthenticator;

import java.util.Objects;
import java.util.Optional;

public class JwtTokenAuthenticator implements TokenAuthenticator {

    private final TokenVerifier tokenVerifier;

    public JwtTokenAuthenticator(TokenVerifier tokenVerifier) {
        this.tokenVerifier = Objects.requireNonNull(tokenVerifier);
    }

    @Override
    public Optional<String> authenticateBearerToken(String token) {
        try {
            String playerId = tokenVerifier.verify(new SessionToken(token)).value();
            return Optional.of(playerId);
        } catch (SessionException e) {
            return Optional.empty();
        }
    }
}