package runtime.session.domain;

import runtime.session.domain.partofsession.SessionPlayerId;
import runtime.session.domain.partofsession.SessionToken;

public interface TokenVerifier {

    SessionPlayerId verify(SessionToken token);


}
