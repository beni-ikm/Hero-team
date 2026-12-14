package runtime.session.domain;

import runtime.session.domain.partofsession.SessionEmail;
import runtime.session.domain.partofsession.SessionId;
import runtime.session.domain.partofsession.SessionPlayerId;
import runtime.session.domain.partofsession.SessionToken;

import java.time.Instant;
import java.util.Objects;

public class Session {

    private final SessionId id;
    private final SessionPlayerId playerId;
    private final SessionEmail email;
    private final SessionToken token;
    private final Instant createdAt;

    public Session(
            SessionId id,
            SessionPlayerId playerId,
            SessionEmail email,
            SessionToken token,
            Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.playerId = Objects.requireNonNull(playerId);
        this.email = Objects.requireNonNull(email);
        this.token = Objects.requireNonNull(token);
        this.createdAt = Objects.requireNonNull(createdAt);
    }


    public SessionId id() { return id; }

    public SessionPlayerId playerId() { return playerId; }

    public SessionEmail email() { return email; }

    public SessionToken token() { return token; }

    public Instant createdAt() { return createdAt; }


    @Override
    public boolean equals(Object other) {
        return other instanceof Session session && id.equals(session.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }
}
