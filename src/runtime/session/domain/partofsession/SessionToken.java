package runtime.session.domain.partofsession;

import runtime.session.domain.exception.InvalidSessionTokenException;

public record SessionToken(String value) {

    public SessionToken {
        if (value == null || value.isBlank()) {
            throw new InvalidSessionTokenException();
        }
    }

}
