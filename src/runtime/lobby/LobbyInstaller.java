package runtime.lobby;

import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import runtime.lobby.api.LobbyExceptionMapper;
import runtime.lobby.api.LobbyNotFoundExceptionMapper;
import runtime.lobby.api.LobbyResource;
import runtime.lobby.api.LobbyResponseMapper;
import runtime.lobby.api.NotHostExceptionMapper;
import runtime.lobby.application.GetLobbyUseCase;
import runtime.lobby.application.JoinLobbyUseCase;
import runtime.lobby.application.LeaveLobbyUseCase;
import runtime.lobby.application.ListJoinableLobbiesUseCase;
import runtime.lobby.application.LobbyOutputMapper;
import runtime.lobby.application.port.PlayerPseudonyms;
import runtime.lobby.domain.LobbyRepository;
import runtime.lobby.infra.InMemoryLobbyRoomRepository;
import runtime.lobby.infrastructure.InMemoryLobbyRepository;
import runtime.lobby.infrastructure.LobbyPersistenceMapper;
import runtime.lobby.infrastructure.PlayerRepositoryPseudonyms;
import runtime.player.domain.PlayerRepository;
import runtime.shared.api.ApiExceptionMapper;

public class LobbyInstaller {

    private final LobbyRepository lobbyRepository;
    private final PlayerPseudonyms playerPseudonyms;

    public LobbyInstaller(PlayerRepository playerRepository) {
        this(new InMemoryLobbyRepository(new LobbyPersistenceMapper()),
                new PlayerRepositoryPseudonyms(playerRepository));
    }

    public LobbyInstaller(LobbyRepository lobbyRepository, PlayerPseudonyms playerPseudonyms) {
        this.lobbyRepository = lobbyRepository;
        this.playerPseudonyms = playerPseudonyms;
    }

    public LobbyRepository lobbyRepository() {
        return lobbyRepository;
    }

    public void install(ResourceConfig resourceConfig) {
        LobbyOutputMapper outputMapper = new LobbyOutputMapper(playerPseudonyms);
        LeaveLobbyUseCase leaveLobbyUseCase = new LeaveLobbyUseCase(new InMemoryLobbyRoomRepository());
        ListJoinableLobbiesUseCase listJoinableLobbiesUseCase =
                new ListJoinableLobbiesUseCase(lobbyRepository, outputMapper);
        GetLobbyUseCase getLobbyUseCase = new GetLobbyUseCase(lobbyRepository, outputMapper);
        JoinLobbyUseCase joinLobbyUseCase = new JoinLobbyUseCase(lobbyRepository, outputMapper);

        resourceConfig.register(LobbyResource.class);
        resourceConfig.register(ApiExceptionMapper.class);
        resourceConfig.register(new LobbyExceptionMapper());
        resourceConfig.register(new LobbyNotFoundExceptionMapper());
        resourceConfig.register(new NotHostExceptionMapper());

        resourceConfig.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(leaveLobbyUseCase).to(LeaveLobbyUseCase.class);
                bind(listJoinableLobbiesUseCase).to(ListJoinableLobbiesUseCase.class);
                bind(getLobbyUseCase).to(GetLobbyUseCase.class);
                bind(joinLobbyUseCase).to(JoinLobbyUseCase.class);
                bind(new LobbyResponseMapper()).to(LobbyResponseMapper.class);
            }
        });
    }
}
