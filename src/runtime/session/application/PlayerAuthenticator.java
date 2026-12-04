package runtime.session.application;

import runtime.session.domain.partofsession.SessionEmail;
import runtime.session.domain.partofsession.SessionPlayerId;

import java.util.Optional;

public interface PlayerAuthenticator {

    Optional<SessionPlayerId> authenticate(
            SessionEmail email,
            String rawPassword);

}
