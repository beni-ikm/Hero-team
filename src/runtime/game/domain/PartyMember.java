package runtime.game.domain;

import runtime.lobby.domain.partOfLobby.HeroId;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.Objects;

public record PartyMember(HeroId heroId, PlayerId playerId) {

    public PartyMember {
        Objects.requireNonNull(heroId);
        Objects.requireNonNull(playerId);
    }
}
