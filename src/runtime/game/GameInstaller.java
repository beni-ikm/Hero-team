package runtime.game;

import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import runtime.game.api.GameExceptionMapper;
import runtime.game.api.GameResource;
import runtime.game.api.GameResponseMapper;
import runtime.game.application.GameOutputMapper;
import runtime.game.application.StartGameUseCase;
import runtime.game.domain.GameFactory;
import runtime.game.infrastructure.GamePersistenceMapper;
import runtime.game.infrastructure.InMemoryGameRepository;
import runtime.lobby.domain.LobbyRepository;

public class GameInstaller {

    private final LobbyRepository lobbyRepository;

    public GameInstaller(LobbyRepository lobbyRepository) {
        this.lobbyRepository = lobbyRepository;
    }

    public void install(ResourceConfig resourceConfig) {
        StartGameUseCase startGameUseCase = new StartGameUseCase(
                lobbyRepository,
                new GameFactory(),
                new InMemoryGameRepository(new GamePersistenceMapper()),
                new GameOutputMapper());

        resourceConfig.register(GameResource.class);
        resourceConfig.register(new GameExceptionMapper());

        resourceConfig.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(startGameUseCase).to(StartGameUseCase.class);
                bind(new GameResponseMapper()).to(GameResponseMapper.class);
            }
        });
    }
}
