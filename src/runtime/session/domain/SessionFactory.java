package runtime.session.domain;

import runtime.session.domain.partofsession.SessionEmail;
import runtime.session.domain.partofsession.SessionId;
import runtime.session.domain.partofsession.SessionPlayerId;
import runtime.session.domain.partofsession.SessionToken;

import java.time.Instant;
import java.util.Objects;

public class SessionFactory {

    private final TokenGenerator tokenGenerator;


    public SessionFactory(TokenGenerator tokenGenerator) {
        this.tokenGenerator = Objects.requireNonNull(tokenGenerator);
    }

    public Session create(SessionPlayerId playerId, SessionEmail email){
        SessionId id = SessionId.generate();
        Instant now = Instant.now();
        SessionToken token = tokenGenerator.generate(
                id,
                playerId,
                now);
        return new Session(
                id,
                playerId,
                email,
                token,
                now);


    }

}
