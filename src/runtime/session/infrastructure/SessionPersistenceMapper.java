package runtime.session.infrastructure;

import runtime.session.domain.Session;
import runtime.session.domain.partofsession.SessionEmail;
import runtime.session.domain.partofsession.SessionId;
import runtime.session.domain.partofsession.SessionPlayerId;
import runtime.session.domain.partofsession.SessionToken;

public class SessionPersistenceMapper {

    public SessionPersistenceModel toPersistence(Session session) {
        return new SessionPersistenceModel(
                session.id().value(),
                session.playerId().value(),
                session.email().value(),
                session.token().value(),
                session.createdAt()
        );
    }

    public Session toDomain(SessionPersistenceModel model) {
        return new Session(
                new SessionId(model.id()),
                new SessionPlayerId(model.playerId()),
                new SessionEmail(model.email()),
                new SessionToken(model.token()),
                model.createdAt()
        );

    }

}
