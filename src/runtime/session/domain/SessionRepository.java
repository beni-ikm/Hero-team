package runtime.session.domain;

import runtime.session.domain.partofsession.SessionToken;

import java.util.Optional;

public interface SessionRepository {

    void save(Session session);

    Optional<Session> findByToken(SessionToken token);


}
