package runtime.session.domain;

import runtime.session.domain.partofsession.SessionId;
import runtime.session.domain.partofsession.SessionPlayerId;
import runtime.session.domain.partofsession.SessionToken;

import java.time.Instant;

// Port : produit le jeton signé d'une session.
// L'implémentation (JWT) vit dans l'infrastructure.
public interface TokenGenerator {

    SessionToken generate(
            SessionId sessionId,
            SessionPlayerId playerId,
            Instant issuedAt);
}
