package runtime.lobby.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import runtime.hero.application.CreateHeroCommand;
import runtime.hero.application.CreateHeroUseCase;
import runtime.hero.application.HeroOutputMapper;
import runtime.hero.domain.HeroFactory;
import runtime.hero.infrastructure.InMemoryHeroRepository;
import runtime.lobby.application.port.HeroLookup;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.LobbyFactory;
import runtime.lobby.domain.exception.GameAlreadyStartedException;
import runtime.lobby.domain.exception.HeroSelectionException;
import runtime.lobby.domain.exception.LobbyNotFoundException;
import runtime.lobby.domain.partOfLobby.PlayerId;
import runtime.lobby.infrastructure.HeroRepositoryHeroLookup;
import runtime.lobby.infrastructure.InMemoryLobbyRepository;
import runtime.lobby.infrastructure.LobbyPersistenceMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SelectHeroUseCaseTest {

    private InMemoryLobbyRepository lobbyRepository;
    private CreateHeroUseCase createHero;
    private LobbyOutputMapper outputMapper;
    private SelectHeroUseCase selectHero;

    @BeforeEach
    void setUp() {
        InMemoryHeroRepository heroRepository = new InMemoryHeroRepository();
        HeroLookup heroLookup = new HeroRepositoryHeroLookup(heroRepository);
        lobbyRepository = new InMemoryLobbyRepository(new LobbyPersistenceMapper());
        outputMapper = new LobbyOutputMapper(playerId -> Optional.of("pseudo-" + playerId.value()), heroLookup);
        createHero = new CreateHeroUseCase(new HeroFactory(), heroRepository, new HeroOutputMapper());
        selectHero = new SelectHeroUseCase(lobbyRepository, heroLookup, outputMapper);
    }

    // Crée un héros pour ce joueur et renvoie son identifiant
    private String newHero(String owner, String name) {
        return createHero.execute(new CreateHeroCommand(owner, name, "HUMAN", "WARRIOR",
                10, 10, 10, 10, 10, 10)).id();
    }

    // Crée un lobby dont le premier joueur est l'hôte ; les autres le rejoignent
    private String newLobby(String host, String... others) {
        Lobby lobby = new LobbyFactory().create(new PlayerId(host));
        for (String other : others) {
            lobby.join(new PlayerId(other));
        }
        lobbyRepository.save(lobby);
        return lobby.id().value();
    }

    private LobbyOutput select(String lobbyId, String requester, String target, String heroId) {
        return selectHero.execute(new SelectHeroCommand(requester, lobbyId, target, heroId));
    }

    private LobbyOutput.PlayerOutput player(LobbyOutput lobby, String playerId) {
        return lobby.players().stream().filter(p -> p.playerId().equals(playerId)).findFirst().orElseThrow();
    }

    private void assertRefused(String code, Runnable action) {
        HeroSelectionException error = assertThrows(HeroSelectionException.class, action::run);
        assertEquals(code, error.code());
    }

    private void startGame(String lobbyId, String host) {
        Lobby lobby = lobbyRepository.fetchById(new runtime.lobby.domain.partOfLobby.LobbyId(lobbyId));
        lobby.start(new PlayerId(host));
        lobbyRepository.save(lobby);
    }

    @Test
    void unMembreSelectionneSonHerosEtLesAutresLeVoient() {
        String lobbyId = newLobby("p-1", "p-2");
        String heroId = newHero("p-1", "Thorin");

        LobbyOutput result = select(lobbyId, "p-1", "p-1", heroId);

        assertEquals(heroId, player(result, "p-1").hero().id());
        assertEquals("Thorin", player(result, "p-1").hero().name());
        assertEquals(null, player(result, "p-2").hero());

        // Le choix est enregistré : un autre membre qui consulte le lobby le voit
        LobbyOutput seenByOthers = outputMapper.toOutput(
                lobbyRepository.fetchById(new runtime.lobby.domain.partOfLobby.LobbyId(lobbyId)));
        assertEquals("Thorin", player(seenByOthers, "p-1").hero().name());
    }

    @Test
    void uneNouvelleSelectionRemplaceLaPrecedente() {
        String lobbyId = newLobby("p-1");
        String first = newHero("p-1", "Thorin");
        String second = newHero("p-1", "Gimli");

        select(lobbyId, "p-1", "p-1", first);
        LobbyOutput result = select(lobbyId, "p-1", "p-1", second);

        assertEquals(second, player(result, "p-1").hero().id());
        assertEquals("Gimli", player(result, "p-1").hero().name());
    }

    @Test
    void onNePeutPasSelectionnerPourUnAutreJoueur() {
        String lobbyId = newLobby("p-1", "p-2");
        String heroId = newHero("p-2", "Legolas");

        assertRefused("FORBIDDEN", () -> select(lobbyId, "p-1", "p-2", heroId));
    }

    @Test
    void onNePeutPasSelectionnerLeHerosDUnAutreJoueur() {
        String lobbyId = newLobby("p-1", "p-2");
        String heroOfP2 = newHero("p-2", "Legolas");

        assertRefused("FORBIDDEN", () -> select(lobbyId, "p-1", "p-1", heroOfP2));
    }

    @Test
    void unLobbyInexistantEstIntrouvable() {
        String heroId = newHero("p-1", "Thorin");

        assertThrows(LobbyNotFoundException.class, () -> select("L-inconnu", "p-1", "p-1", heroId));
    }

    @Test
    void unHerosInexistantEstIntrouvable() {
        String lobbyId = newLobby("p-1");

        assertRefused("HERO_NOT_FOUND", () -> select(lobbyId, "p-1", "p-1", "h-99"));
    }

    @Test
    void unJoueurQuiNEstPasMembreNePeutPasSelectionner() {
        String lobbyId = newLobby("p-1");
        String heroId = newHero("p-3", "Aragorn");

        assertRefused("PLAYER_NOT_IN_LOBBY", () -> select(lobbyId, "p-3", "p-3", heroId));
    }

    @Test
    void unHerosDejaEngageDansUnePartieEnCoursEstRefuse() {
        String gameLobby = newLobby("p-1", "p-2");
        String heroOfP1 = newHero("p-1", "Thorin");
        String heroOfP2 = newHero("p-2", "Legolas");
        select(gameLobby, "p-1", "p-1", heroOfP1);
        select(gameLobby, "p-2", "p-2", heroOfP2);
        startGame(gameLobby, "p-1");

        String otherLobby = newLobby("p-1");

        assertRefused("HERO_IN_GAME", () -> select(otherLobby, "p-1", "p-1", heroOfP1));
    }

    @Test
    void personneNePeutChangerDeHerosQuandLaPartieEstLancee() {
        String lobbyId = newLobby("p-1", "p-2");
        String heroOfP1 = newHero("p-1", "Thorin");
        String otherHero = newHero("p-1", "Gimli");
        select(lobbyId, "p-1", "p-1", heroOfP1);
        select(lobbyId, "p-2", "p-2", newHero("p-2", "Legolas"));
        startGame(lobbyId, "p-1");

        assertThrows(GameAlreadyStartedException.class, () -> select(lobbyId, "p-1", "p-1", otherHero));
    }

    @Test
    void unHeroIdAbsentEstRefuse() {
        String lobbyId = newLobby("p-1");

        assertRefused("INVALID_REQUEST", () -> select(lobbyId, "p-1", "p-1", null));
        assertRefused("INVALID_REQUEST", () -> select(lobbyId, "p-1", "p-1", " "));
    }
}