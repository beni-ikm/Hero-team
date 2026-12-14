package runtime.session.domain.partofsession;


import runtime.session.domain.exception.SessionPlayerIdNotFoundException;

import java.util.Objects;

public record SessionPlayerId(String value ) {

    public SessionPlayerId {

        if(value == null || value.isBlank()) {
            throw new SessionPlayerIdNotFoundException();
        }
        Objects.requireNonNull(value);
    }

}
