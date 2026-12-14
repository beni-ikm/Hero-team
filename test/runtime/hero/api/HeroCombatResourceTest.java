package runtime.hero.api;

import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;
import runtime.game.domain.Game;
import runtime.game.domain.GameId;
import runtime.game.domain.Party;
import runtime.game.domain.PartyMember;
import runtime.game.infrastructure.GamePersistenceMapper;
import runtime.game.infrastructure.InMemoryGameRepository;
import runtime.hero.HeroInstaller;
import runtime.hero.domain.Hero;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.equipment.Item;
import runtime.hero.infrastructure.InMemoryHeroRepository;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.partOfLobby.HeroId;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.lobby.domain.partOfLobby.PlayerId;
import runtime.lobby.infrastructure.InMemoryLobbyRepository;
import runtime.lobby.infrastructure.LobbyPersistenceMapper;
import runtime.shared.api.TokenAuthenticator;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;

class HeroCombatResourceTest extends JerseyTest {

    private InMemoryHeroRepository heroes;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        heroes = new InMemoryHeroRepository();
        Hero attacker = createHero("hero-1", "player-1", "Aria");
        Hero target = createHero("hero-2", "player-2", "Bram");
        attacker.addToInventory(Item.HEALING_POTION);
        attacker.takeDamage(4);
        heroes.save(attacker);
        heroes.save(target);

        InMemoryLobbyRepository lobbies = new InMemoryLobbyRepository(new LobbyPersistenceMapper());
        PlayerId attackerPlayer = new PlayerId("player-1");
        PlayerId targetPlayer = new PlayerId("player-2");
        Lobby lobby = new Lobby(
                new LobbyId("lobby-1"),
                attackerPlayer,
                List.of(attackerPlayer, targetPlayer),
                Map.of(attackerPlayer, new HeroId(attacker.getId().value()),
                        targetPlayer, new HeroId(target.getId().value())),
                LobbyStatus.started());
        lobbies.save(lobby);

        InMemoryGameRepository games = new InMemoryGameRepository(new GamePersistenceMapper());
        games.save(new Game(
                new GameId("game-1"),
                new LobbyId("lobby-1"),
                new Party(List.of(
                        new PartyMember(new HeroId(attacker.getId().value()), attackerPlayer),
                        new PartyMember(new HeroId(target.getId().value()), targetPlayer)))));

        ResourceConfig config = new ResourceConfig();
        new HeroInstaller(heroes).install(config, games, lobbies);
        TokenAuthenticator tokens = token -> Optional.of(token)
                .filter(value -> value.startsWith("token-"))
                .map(value -> value.substring("token-".length()));
        config.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(tokens).to(TokenAuthenticator.class);
            }
        });
        return config;
    }

    @Test
    void useItemRouteConsumesAnOwnedPotion() {
        Response response = target("heroes/hero-1/item-uses").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer token-player-1")
                .post(Entity.json("{\"equipmentId\":\"healing-potion\"}"));

        assertThat(response.getStatus()).isEqualTo(200);
        String body = response.readEntity(String.class);
        assertThat(body).contains("\"equipmentId\":\"healing-potion\"");
        assertThat(body).contains("\"healed\":4");
    }

    @Test
    void attackRouteRequiresAuthentication() {
        Response response = target("heroes/hero-1/attacks").request()
                .post(Entity.json("{\"targetHeroId\":\"hero-2\"}"));

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void attackRouteAllowsCombatAgainstAnotherHeroInTheActiveGame() {
        Response response = target("heroes/hero-1/attacks").request()
                .header(HttpHeaders.AUTHORIZATION, "Bearer token-player-1")
                .post(Entity.json("{\"targetHeroId\":\"hero-2\"}"));

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.readEntity(String.class)).contains("\"targetId\":\"hero-2\"");
    }

    private Hero createHero(String id, String playerId, String name) {
        return new HeroFactory().create(id, playerId, name, "HUMAN", "WARRIOR",
                15, 12, 14, 8, 10, 10);
    }
}
