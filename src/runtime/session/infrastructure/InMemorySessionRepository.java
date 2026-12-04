package runtime.session.infrastructure;

import runtime.session.domain.Session;
import runtime.session.domain.SessionRepository;
import runtime.session.domain.partofsession.SessionToken;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemorySessionRepository implements SessionRepository {

    private final Map<String, SessionPersistenceModel> sessionsByToken = new ConcurrentHashMap<>();
    private final SessionPersistenceMapper persistenceMapper;

    public InMemorySessionRepository(SessionPersistenceMapper persistenceMapper) {
        this.persistenceMapper = Objects.requireNonNull(persistenceMapper);
    }

    @Override
    public void save(Session session) {
        SessionPersistenceModel model = persistenceMapper.toPersistence(session);
        sessionsByToken.put(model.token(), model);
    }

    @Override
    public Optional<Session> findByToken(SessionToken token) {
        Objects.requireNonNull(token, "token must not be null");
        return Optional.ofNullable(sessionsByToken.get(token.value()))
                .map(persistenceMapper::toDomain);
    }
}
