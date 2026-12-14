package runtime.lobby.api;

import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import runtime.lobby.LobbyInstaller;
import runtime.lobby.api.dto.LobbyResponse;
import runtime.lobby.api.dto.LobbySummaryResponse;
import runtime.lobby.domain.Lobby;
import runtime.lobby.domain.partOfLobby.LobbyId;
import runtime.lobby.domain.partOfLobby.LobbyStatus;
import runtime.player.domain.Player;
import runtime.player.domain.PlayerEmail;
import runtime.player.domain.PlayerId;
import runtime.player.domain.PlayerPassword;
import runtime.player.domain.PlayerPseudonym;
import runtime.lobby.infrastructure.InMemoryLobbyRepository;
import runtime.lobby.infrastructure.LobbyPersistenceMapper;
import runtime.lobby.infrastructure.PlayerRepositoryPseudonyms;
import runtime.player.PlayerInstaller;
import runtime.player.domain.PasswordHasher;
import runtime.player.infrastructure.InMemoryPlayerRepository;
import runtime.player.infrastructure.PlayerPersistenceMapper;
import runtime.shared.api.ApiError;
import runtime.shared.api.TokenAuthenticator;

import java.util.List;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.Mockito.mock;

class LobbyResourceTest extends JerseyTest {

    private static final String ARIA_TOKEN = "Bearer token-p-7f3a";
    private static final String BRAM_TOKEN = "Bearer token-p-91bc";
    private static final runtime.lobby.domain.partOfLobby.PlayerId ARIA = new runtime.lobby.domain.partOfLobby.PlayerId("p-7f3a");

    private InMemoryLobbyRepository lobbyRepository;
    private PlayerInstaller playerInstaller;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        lobbyRepository = new InMemoryLobbyRepository(new LobbyPersistenceMapper());
        playerInstaller = new PlayerInstaller(
                new InMemoryPlayerRepository(new PlayerPersistenceMapper()), mock(PasswordHasher.class));
        ResourceConfig resourceConfig = new ResourceConfig();
        playerInstaller.install(resourceConfig);
        TokenAuthenticator devTokens = token -> Optional.of(token)
                .filter(value -> value.startsWith("token-"))
                .map(value -> value.substring("token-".length()));
        resourceConfig.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(devTokens).to(TokenAuthenticator.class);
            }
        });
        new LobbyInstaller(lobbyRepository, new PlayerRepositoryPseudonyms(playerInstaller.playerRepository()), heroId -> Optional.empty())
                .install(resourceConfig);
        return resourceConfig;
    }

    @BeforeEach
    void seedPlayerAndLobby() {
        playerInstaller.playerRepository().save(new Player(
                new PlayerId("p-7f3a"),
                new PlayerPseudonym("Aria"),
                new PlayerEmail("aria@mail.com"),
                new PlayerPassword("$argon2id$hash")));
        playerInstaller.playerRepository().save(new Player(
                new PlayerId("p-91bc"),
                new PlayerPseudonym("Bram"),
                new PlayerEmail("bram@mail.com"),
                new PlayerPassword("$argon2id$hash")));
        lobbyRepository.save(new Lobby(new LobbyId("l-12"), ARIA, List.of(ARIA), LobbyStatus.open()));    }

    @Test
    void listLobbies_returnsJoinableLobbies() {
        Response response = target("lobbies").request().header(HttpHeaders.AUTHORIZATION, ARIA_TOKEN).get();

        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.readEntity(new GenericType<List<LobbySummaryResponse>>() {}))
                .containsExactly(new LobbySummaryResponse("l-12", "p-7f3a", 1, 4));
    }

    @Test
    void listLobbies_withoutToken_isNotAuthenticated() {
        Response response = target("lobbies").request().get();

        assertThat(response.getStatus()).isEqualTo(401);
    }

    @Test
    void createLobby_createsLobbyForAuthenticatedPlayer() {
        playerInstaller.playerRepository().save(new Player(
                new PlayerId("p-91bc"),
                new PlayerPseudonym("Bram"),
                new PlayerEmail("bram@mail.com"),
                new PlayerPassword("$argon2id$hash")));

        Response response = target("lobbies").request()
                .header(HttpHeaders.AUTHORIZATION, BRAM_TOKEN)
                .post(null);

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(response.getLocation().getPath()).startsWith("/lobbies/");
        LobbyResponse lobby = response.readEntity(LobbyResponse.class);
        assertThat(lobby.hostId()).isEqualTo("p-91bc");
        assertThat(lobby.players()).hasSize(1);
        assertThat(lobby.availableSeats()).isEqualTo(3);
    }

    @Test
    void lobbyDetail_showsPseudonymButNeverEmail() {
        Response response = target("lobbies/l-12").request().header(HttpHeaders.AUTHORIZATION, ARIA_TOKEN).get();

        assertThat(response.getStatus()).isEqualTo(200);
        String body = response.readEntity(String.class);
        assertThat(body).contains("\"pseudonym\":\"Aria\"");
        assertThat(body).contains("\"hostId\":\"p-7f3a\"");
        assertThat(body).doesNotContain("aria@mail.com");
    }

    @Test
    void unknownLobby_isNotFound() {
        Response response = target("lobbies/l-404").request().header(HttpHeaders.AUTHORIZATION, ARIA_TOKEN).get();

        assertThat(response.getStatus()).isEqualTo(404);
        assertThat(response.readEntity(ApiError.class).error()).isEqualTo("LOBBY_NOT_FOUND");
    }

    @Test
    void joinLobby_isCreatedWithLocationAndUpdatedLobby() {
        Response response = target("lobbies/l-12/players").request()
                .header(HttpHeaders.AUTHORIZATION, BRAM_TOKEN).post(null);

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(response.getLocation().getPath()).isEqualTo("/lobbies/l-12/players/p-91bc");
        LobbyResponse lobby = response.readEntity(LobbyResponse.class);
        assertThat(lobby.availableSeats()).isEqualTo(2);
    }

    @Test
    void joinLobbyTwice_isAConflict() {
        target("lobbies/l-12/players").request().header(HttpHeaders.AUTHORIZATION, BRAM_TOKEN).post(null);

        Response response = target("lobbies/l-12/players").request()
                .header(HttpHeaders.AUTHORIZATION, BRAM_TOKEN).post(null);

        assertThat(response.getStatus()).isEqualTo(409);
        assertThat(response.readEntity(ApiError.class).error()).isEqualTo("ALREADY_MEMBER");
    }

    @Test
    void joinUnknownLobby_isNotFound() {
        Response response = target("lobbies/l-404/players").request()
                .header(HttpHeaders.AUTHORIZATION, BRAM_TOKEN).post(null);

        assertThat(response.getStatus()).isEqualTo(404);
        assertThat(response.readEntity(ApiError.class).error()).isEqualTo("LOBBY_NOT_FOUND");
    }

    @Test
    void leaveLobby_returnsNoContentAndTransfersHost() {
        target("lobbies/l-12/players").request()
                .header(HttpHeaders.AUTHORIZATION, BRAM_TOKEN).post(null);

        Response response = target("lobbies/l-12/players/p-7f3a").request()
                .header(HttpHeaders.AUTHORIZATION, ARIA_TOKEN).delete();

        assertThat(response.getStatus()).isEqualTo(204);
        LobbyResponse lobby = target("lobbies/l-12").request()
                .header(HttpHeaders.AUTHORIZATION, BRAM_TOKEN).get(LobbyResponse.class);
        assertThat(lobby.hostId()).isEqualTo("p-91bc");
        assertThat(lobby.players()).hasSize(1);
    }

    @Test
    void leavingAsAnotherPlayerIsForbidden() {
        target("lobbies/l-12/players").request()
                .header(HttpHeaders.AUTHORIZATION, BRAM_TOKEN).post(null);

        Response response = target("lobbies/l-12/players/p-91bc").request()
                .header(HttpHeaders.AUTHORIZATION, ARIA_TOKEN).delete();

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(lobbyRepository.fetchById(new LobbyId("l-12")).playerCount()).isEqualTo(2);
    }

    @Test
    void lastPlayerLeavingClosesAndHidesTheLobbyFromTheJoinableList() {
        Response response = target("lobbies/l-12/players/p-7f3a").request()
                .header(HttpHeaders.AUTHORIZATION, ARIA_TOKEN).delete();

        assertThat(response.getStatus()).isEqualTo(204);
        assertThat(lobbyRepository.fetchById(new LobbyId("l-12")).status()).isEqualTo(LobbyStatus.close());
        List<LobbySummaryResponse> lobbies = target("lobbies").request()
                .header(HttpHeaders.AUTHORIZATION, ARIA_TOKEN).get(new GenericType<>() {});
        assertThat(lobbies).isEmpty();
    }
}
