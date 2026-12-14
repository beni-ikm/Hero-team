package runtime.lobby;

import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import runtime.hero.domain.HeroRepository;
import runtime.lobby.api.*;
import runtime.lobby.application.*;
import runtime.lobby.application.port.HeroLookup;
import runtime.lobby.application.port.PlayerPseudonyms;
import runtime.lobby.domain.LobbyFactory;
import runtime.lobby.domain.LobbyRepository;
import runtime.lobby.infrastructure.HeroRepositoryHeroLookup;
import runtime.lobby.infrastructure.InMemoryLobbyRepository;
import runtime.lobby.infrastructure.LobbyPersistenceMapper;
import runtime.lobby.infrastructure.PlayerRepositoryPseudonyms;
import runtime.player.domain.PlayerRepository;
import runtime.shared.api.ApiExceptionMapper;

public class LobbyInstaller {

    private final LobbyRepository lobbyRepository;
    private final PlayerPseudonyms playerPseudonyms;
    private final HeroLookup heroLookup;

    public LobbyInstaller(PlayerRepository playerRepository, HeroRepository heroRepository) {
        this(new InMemoryLobbyRepository(new LobbyPersistenceMapper()),
                new PlayerRepositoryPseudonyms(playerRepository),
                new HeroRepositoryHeroLookup(heroRepository));
    }

    public LobbyInstaller(LobbyRepository lobbyRepository, PlayerPseudonyms playerPseudonyms, HeroLookup heroLookup) {
        this.lobbyRepository = lobbyRepository;
        this.playerPseudonyms = playerPseudonyms;
        this.heroLookup = heroLookup;
    }

    public LobbyRepository lobbyRepository() {
        return lobbyRepository;
    }

    public void install(ResourceConfig resourceConfig) {
        LobbyOutputMapper outputMapper = new LobbyOutputMapper(playerPseudonyms, heroLookup);
        CreateLobbyUseCase createLobbyUseCase =
                new CreateLobbyUseCase(new LobbyFactory(), lobbyRepository, outputMapper);
        LeaveLobbyUseCase leaveLobbyUseCase = new LeaveLobbyUseCase(lobbyRepository);
        ListJoinableLobbiesUseCase listJoinableLobbiesUseCase =
                new ListJoinableLobbiesUseCase(lobbyRepository, outputMapper);
        GetLobbyUseCase getLobbyUseCase = new GetLobbyUseCase(lobbyRepository, outputMapper);
        JoinLobbyUseCase joinLobbyUseCase = new JoinLobbyUseCase(lobbyRepository, outputMapper);
        SelectHeroUseCase selectHeroUseCase = new SelectHeroUseCase(lobbyRepository, heroLookup, outputMapper);

        resourceConfig.register(LobbyResource.class);
        resourceConfig.register(ApiExceptionMapper.class);
        resourceConfig.register(new LobbyExceptionMapper());
        resourceConfig.register(new LobbyNotFoundExceptionMapper());
        resourceConfig.register(new NotHostExceptionMapper());
        resourceConfig.register(new HeroSelectionExceptionMapper());

        resourceConfig.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(createLobbyUseCase).to(CreateLobbyUseCase.class);
                bind(leaveLobbyUseCase).to(LeaveLobbyUseCase.class);
                bind(listJoinableLobbiesUseCase).to(ListJoinableLobbiesUseCase.class);
                bind(getLobbyUseCase).to(GetLobbyUseCase.class);
                bind(joinLobbyUseCase).to(JoinLobbyUseCase.class);
                bind(selectHeroUseCase).to(SelectHeroUseCase.class);
                bind(new LobbyResponseMapper()).to(LobbyResponseMapper.class);
            }
        });
    }
}
