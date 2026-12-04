package runtime.session.infrastructure;

import java.time.Instant;

public record SessionPersistenceModel(
        String id,
        String playerId,
        String email,
        String token,
        Instant createdAt) {
}
