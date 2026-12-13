package runtime.session.domain.partofsession;

import runtime.session.domain.exception.SessionEmailNotFoundException;

import java.util.Objects;

public record SessionEmail(String value) {

    public SessionEmail {

        if(value == null || value.isBlank()) {
            throw new SessionEmailNotFoundException();
        }
        Objects.requireNonNull(value);
    }

}
