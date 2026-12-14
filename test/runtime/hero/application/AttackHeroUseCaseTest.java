package runtime.hero.application;

import org.junit.jupiter.api.Test;
import runtime.game.application.GameOutputMapper;
import runtime.game.application.StartGameCommand;
import runtime.game.application.StartGameUseCase;
import runtime.game.domain.GameFactory;
import runtime.game.infrastructure.GamePersistenceMapper;
import runtime.game.infrastructure.HeroRepositoryGameHeroes;
import runtime.game.infrastructure.InMemoryGameRepository;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.HeroRepository;
import runtime.hero.domain.exception.TargetNotInSameGameException;
import runtime.hero.infrastructure.InMemoryHeroRepository;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.partOfLobby.HeroId;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;
import runtime.lobby.infrastructure.InMemoryLobbyRepository;
import runtime.lobby.infrastructure.LobbyPersistenceMapper;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttackHeroUseCaseTest {

    @Test
    void killingAnOpponentAwardsXpAndFinishesTheGameWithTheWinnerAndRecoveredHealth() {
        InMemoryHeroRepository heroes = new InMemoryHeroRepository();
        Hero attacker = createHero(heroes, "hero-1", "player-1", "WARRIOR");
        Hero target = createHero(heroes, "hero-2", "player-2", "WARRIOR");
        InMemoryLobbyRepository lobbies = readyLobby(attacker, target);
        InMemoryGameRepository games = new InMemoryGameRepository(new GamePersistenceMapper());
        GameOutputMapper outputMapper = new GameOutputMapper(new HeroRepositoryGameHeroes(heroes));

        var startedGame = new StartGameUseCase(lobbies, new GameFactory(), games, outputMapper)
                .execute(new StartGameCommand("player-1", "lobby-1"));

        AttackHeroResult result = new AttackHeroUseCase(heroes, sides -> sides, games, lobbies)
                .execute(new AttackHeroCommand("player-1", "hero-1", "hero-2"));

        assertTrue(result.targetDefeated());
        assertEquals("CRITICAL_HIT", result.outcome());
        assertEquals(300, result.experienceGained());
        assertEquals("FINISHED", result.gameState());
        Hero updatedAttacker = heroes.fetchById(attacker.getId()).orElseThrow();
        Hero updatedTarget = heroes.fetchById(target.getId()).orElseThrow();
        assertEquals(2, updatedAttacker.getLevel().getLevel());
        assertEquals(0, result.targetHitPoints().current());
        assertEquals(updatedTarget.getHitPoints().getMaxHealth(), updatedTarget.getHitPoints().getCurrentHealth());
        var finishedGame = games.fetchById(new runtime.game.domain.GameId(startedGame.id()));
        assertEquals("FINISHED", finishedGame.state().name());
        assertEquals(attacker.getId().value(), finishedGame.winnerHeroId().value());
        assertEquals(LobbyStatus.close(), lobbies.fetchById(new LobbyId("lobby-1")).status());
    }

    @Test
    void cannotAttackAheroOutsideTheActiveGame() {
        InMemoryHeroRepository heroes = new InMemoryHeroRepository();
        Hero attacker = createHero(heroes, "hero-1", "player-1", "WARRIOR");
        Hero target = createHero(heroes, "hero-2", "player-2", "WARRIOR");
        Hero outsider = createHero(heroes, "hero-3", "player-3", "WARRIOR");
        InMemoryLobbyRepository lobbies = readyLobby(attacker, target);
        InMemoryGameRepository games = new InMemoryGameRepository(new GamePersistenceMapper());
        GameOutputMapper outputMapper = new GameOutputMapper(new HeroRepositoryGameHeroes(heroes));
        new StartGameUseCase(lobbies, new GameFactory(), games, outputMapper)
                .execute(new StartGameCommand("player-1", "lobby-1"));

        assertThrows(TargetNotInSameGameException.class,
                () -> new AttackHeroUseCase(heroes, sides -> sides, games, lobbies)
                        .execute(new AttackHeroCommand("player-1", attacker.getId().value(), outsider.getId().value())));
    }

    @Test
    void aNaturalOneMissesAndCausesNoDamage() {
        InMemoryHeroRepository heroes = new InMemoryHeroRepository();
        Hero attacker = createHero(heroes, "hero-1", "player-1", "WARRIOR");
        Hero target = createHero(heroes, "hero-2", "player-2", "WARRIOR");
        InMemoryLobbyRepository lobbies = readyLobby(attacker, target);
        InMemoryGameRepository games = new InMemoryGameRepository(new GamePersistenceMapper());
        GameOutputMapper outputMapper = new GameOutputMapper(new HeroRepositoryGameHeroes(heroes));
        new StartGameUseCase(lobbies, new GameFactory(), games, outputMapper)
                .execute(new StartGameCommand("player-1", "lobby-1"));

        AttackHeroResult result = new AttackHeroUseCase(heroes, sides -> 1, games, lobbies)
                .execute(new AttackHeroCommand("player-1", attacker.getId().value(), target.getId().value()));

        assertEquals("CRITICAL_MISS", result.outcome());
        assertEquals(0, result.damage());
        assertEquals(target.getHitPoints().getMaxHealth(), result.targetHitPoints().current());
        assertEquals(0, result.experienceGained());
    }

    private Hero createHero(HeroRepository repository, String heroId, String playerId, String heroClass) {
        String name = switch (heroId) {
            case "hero-1" -> "Thorin";
            case "hero-2" -> "Eldrin";
            default -> "Jaina";
        };
        Hero hero = new HeroFactory().create(
                heroId, playerId, name, "HUMAN", heroClass, 15, 12, 14, 8, 10, 10);
        repository.save(hero);
        return hero;
    }

    private InMemoryLobbyRepository readyLobby(Hero firstHero, Hero secondHero) {
        InMemoryLobbyRepository repository = new InMemoryLobbyRepository(new LobbyPersistenceMapper());
        PlayerId firstPlayer = new PlayerId("player-1");
        PlayerId secondPlayer = new PlayerId("player-2");
        Lobby lobby = new Lobby(
                new LobbyId("lobby-1"),
                firstPlayer,
                List.of(firstPlayer, secondPlayer),
                Map.of(firstPlayer, new HeroId(firstHero.getId().value()),
                        secondPlayer, new HeroId(secondHero.getId().value())),
                LobbyStatus.open());
        repository.save(lobby);
        return repository;
    }
}
