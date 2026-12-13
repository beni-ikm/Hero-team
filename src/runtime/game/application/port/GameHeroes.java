package runtime.game.application.port;

import runtime.lobby.domain.partOfLobby.HeroId;

public interface GameHeroes {
    HeroStatus statusOf(HeroId heroId);
}
