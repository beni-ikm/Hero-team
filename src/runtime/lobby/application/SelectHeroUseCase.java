package runtime.lobby.application;

import runtime.lobby.application.port.HeroLookup;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyRepository;
import runtime.lobby.domain.exception.HeroInGameException;
import runtime.lobby.domain.exception.InvalidHeroSelectionException;
import runtime.lobby.domain.exception.SelectedHeroNotFoundException;
import runtime.lobby.domain.exception.SelectionForbiddenException;
import runtime.lobby.domain.partOfLobby.HeroId;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.PlayerId;

import java.util.Objects;

public class SelectHeroUseCase {

    private final LobbyRepository lobbyRepository;
    private final HeroLookup heroLookup;
    private final LobbyOutputMapper outputMapper;

    public SelectHeroUseCase(LobbyRepository lobbyRepository, HeroLookup heroLookup, LobbyOutputMapper outputMapper) {
        this.lobbyRepository = Objects.requireNonNull(lobbyRepository);
        this.heroLookup = Objects.requireNonNull(heroLookup);
        this. outputMapper = Objects.requireNonNull(outputMapper);
    }

    public synchronized LobbyOutput execute(SelectHeroCommand command) {
        if (command.heroId() == null || command.heroId().isBlank()) {
            throw new InvalidHeroSelectionException();
        }
        if (!command.requesterPlayerId().equals(command.targetPlayerId())) {
            throw new SelectionForbiddenException();
        }

        Lobby lobby = lobbyRepository.fetchById(new LobbyId(command.lobbyId()));
        PlayerId playerId = new PlayerId(command.targetPlayerId());
        lobby.ensureCanSelectHero(playerId);

        HeroLookup.HeroInfo hero = heroLookup.findById(command.heroId())
                .orElseThrow(() -> new SelectedHeroNotFoundException(command.heroId()));
        if (!hero.ownerId().equals(command.requesterPlayerId())) {
            throw new SelectionForbiddenException();
        }

        HeroId heroId = new HeroId(hero.id());
        if (isEngagedInStartedGame(heroId)) {
            throw new HeroInGameException();
        }

        lobby.selectedHero(playerId, heroId);
        lobbyRepository.save(lobby);

        return outputMapper.toOutput(lobby);
    }

    private boolean isEngagedInStartedGame(HeroId heroId) {
        return lobbyRepository.findAll().stream()
                .anyMatch(lobby -> lobby.status().isStarted() && lobby.selectedHeroes().containsValue(heroId));
    }

}
