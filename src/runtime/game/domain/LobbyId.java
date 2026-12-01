package runtime.game.domain;

import java.util.Objects;

public record PartyMember(HeroId heroId, PlayerId playerId) {

    public PartyMember {
        Objects.requireNonNull(heroId);
        Objects.requireNonNull(playerId);
    }
}
