package runtime.game.api;

import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;
import runtime.game.GameInstaller;
import runtime.game.api.dto.GameResponse;
import runtime.hero.domain.HeroFactory;
import runtime.hero.domain.HeroRepository;
import runtime.hero.infrastructure.InMemoryHeroRepository;
import runtime.lobby.infrastructure.InMemoryLobbyRepository;
import runtime.lobby.infrastructure.LobbyPersistenceMapper;
import runtime.shared.api.TokenAuthenticator;

import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static runtime.lobby.domain.fixtures.LobbyBuilder.aLobby;

class GameResourceTest extends JerseyTest {

    private static final String HOST_TOKEN = "Bearer token-p-7f3a";
    private static final String GUEST_TOKEN = "Bearer token-p-91bc";
    private static final String OUTSIDER_TOKEN = "Bearer token-p-0000";

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        InMemoryLobbyRepository lobbyRepository = new InMemoryLobbyRepository(new LobbyPersistenceMapper());
        lobbyRepository.save(aLobby().withGuest().withHostReady().withGuestReady().build());

        HeroRepository heroRepository = new InMemoryHeroRepository();
        HeroFactory heroFactory = new HeroFactory();
        heroRepository.save(heroFactory.create("h-3", "p-7f3a", "Thorin", "HUMAN", "WARRIOR", 10, 10, 10, 10, 10, 10));
        heroRepository.save(heroFactory.create("h-8", "p-91bc", "Eldrin", "HUMAN", "RANGER", 10, 10, 10, 10, 10, 10));

        ResourceConfig resourceConfig = new ResourceConfig();
        new GameInstaller(lobbyRepository, heroRepository).install(resourceConfig);
        TokenAuthenticator devTokens = token -> Optional.of(token)
                .filter(value -> value.startsWith("token-"))
                .map(value -> value.substring("token-".length()));
        resourceConfig.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(devTokens).to(TokenAuthenticator.class);
            }
        });
        return resourceConfig;
    }

    @Test
    void startGame_returnsTheFullGameWithEveryHeroAtFullHitPoints() {
        Response response = startGame();

        assertThat(response.getStatus()).isEqualTo(201);
        GameResponse game = response.readEntity(GameResponse.class);
        assertThat(response.getLocation().getPath()).endsWith("/games/" + game.id());
        assertThat(game.lobbyId()).isEqualTo("l-12");
        assertThat(game.mode()).isEqualTo("FREE_FOR_ALL");
        assertThat(game.state()).isEqualTo("IN_PROGRESS");
        assertThat(game.winnerHeroId()).isNull();
        assertThat(game.heroes()).containsExactly(
                new GameResponse.Hero("h-3", "Thorin", "p-7f3a", 1, new GameResponse.HitPoints(12, 12)),
                new GameResponse.Hero("h-8", "Eldrin", "p-91bc", 1, new GameResponse.HitPoints(10, 10)))
                .inOrder();
    }

    @Test
    void getGame_byAPlayerOfTheGame_showsTheSameRepresentationAsTheLaunch() {
        GameResponse launched = startGame().readEntity(GameResponse.class);

        Response response = getGame(launched.id(), GUEST_TOKEN);

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.readEntity(GameResponse.class)).isEqualTo(launched);
    }

    @Test
    void getGame_byAPlayerWithNoHeroInTheGame_isForbidden() {
        GameResponse launched = startGame().readEntity(GameResponse.class);

        Response response = getGame(launched.id(), OUTSIDER_TOKEN);

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.readEntity(String.class)).contains("\"error\":\"FORBIDDEN\"");
    }

    @Test
    void getGame_thatDoesNotExist_isNotFound() {
        Response response = getGame("g-unknown", HOST_TOKEN);

        assertThat(response.getStatus()).isEqualTo(404);
        assertThat(response.readEntity(String.class)).contains("\"error\":\"GAME_NOT_FOUND\"");
    }

    private Response startGame() {
        return target("lobbies/l-12/game").request()
                .header(HttpHeaders.AUTHORIZATION, HOST_TOKEN)
                .post(Entity.json(""));
    }

    private Response getGame(String gameId, String token) {
        return target("games/" + gameId).request().header(HttpHeaders.AUTHORIZATION, token).get();
    }
}
