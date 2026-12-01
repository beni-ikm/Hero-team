package runtime.game.domain;

import java.util.List;
import java.util.Objects;

public record LaunchedLobby(LobbyId id, List<PartyMember> members) {

    public LaunchedLobby {
        Objects.requireNonNull(id);
        members = List.copyOf(Objects.requireNonNull(members));
    }
}
