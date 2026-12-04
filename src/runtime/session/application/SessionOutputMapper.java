package runtime.session.application;

import runtime.session.domain.Session;

public class SessionOutputMapper {

        public SessionOutput toOutput(Session session){
            return new SessionOutput(
                    session.playerId().value(),
                    session.token().value()
            );

        }


}
