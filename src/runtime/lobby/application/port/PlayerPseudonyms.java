package runtime.lobby.application.port;

import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.Optional;

public interface PlayerPseudonyms {
    Optional<String> pseudonymOf(PlayerId playerId);
}
