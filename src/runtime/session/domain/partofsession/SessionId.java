package runtime.session.domain.partofsession;

import java.util.Objects;
import java.util.UUID;

public record SessionId (String value) {

    public SessionId {
        Objects.requireNonNull(value);
    }

    public static SessionId generate() {
        return new SessionId(UUID.randomUUID().toString());
    }

}
