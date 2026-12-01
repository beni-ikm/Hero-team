package runtime.game.domain;

import java.util.Objects;

public record LobbyId(String value) {

    public LobbyId {
        Objects.requireNonNull(value);
    }
}
