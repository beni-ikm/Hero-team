package runtime.lobby.domain.partOfLobby;

import runtime.lobby.domain.LobbyState;

import java.util.Objects;

public record LobbyStatus(LobbyState value){

    public LobbyStatus {
        Objects.requireNonNull(value);
    }

    public static LobbyStatus open() {
        return new LobbyStatus(LobbyState.OPEN);
    }

    public static LobbyStatus close() {
        return new LobbyStatus(LobbyState.CLOSED);
    }

    public static LobbyStatus started() {
        return new LobbyStatus(LobbyState.STARTED);
    }

    public boolean isOpen() {
        return value == LobbyState.OPEN;
    }

    public boolean isStarted() {
        return value == LobbyState.STARTED;
    }

    public String valueToString() {
        return value.name();
    }

}
