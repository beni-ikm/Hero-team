package runtime.lobby.domain.fixtures;

import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.partOfLobby.HeroId;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LobbyBuilder {

    public static final LobbyId LOBBY_ID = new LobbyId("l-12");
    public static final PlayerId HOST = new PlayerId("p-7f3a");
    public static final PlayerId GUEST = new PlayerId("p-91bc");
    public static final HeroId HOST_HERO = new HeroId("h-3");
    public static final HeroId GUEST_HERO = new HeroId("h-8");

    private final List<PlayerId> members = new ArrayList<>(List.of(HOST));
    private final Map<PlayerId, HeroId> selectedHeroes = new LinkedHashMap<>();
    private LobbyStatus status = LobbyStatus.open();

    public static LobbyBuilder aLobby() {
        return new LobbyBuilder();
    }

    public LobbyBuilder withGuest() {
        members.add(GUEST);
        return this;
    }

    public LobbyBuilder withHostReady() {
        selectedHeroes.put(HOST, HOST_HERO);
        return this;
    }

    public LobbyBuilder withGuestReady() {
        selectedHeroes.put(GUEST, GUEST_HERO);
        return this;
    }

    public LobbyBuilder started() {
        status = LobbyStatus.started();
        return this;
    }

    public LobbyBuilder closed() {
        status = LobbyStatus.close();
        return this;
    }

    public Lobby build() {
        return new Lobby(LOBBY_ID, HOST, members, selectedHeroes, status);
    }
}
