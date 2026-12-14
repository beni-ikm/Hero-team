package runtime.game;

import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import runtime.game.api.GameExceptionMapper;
import runtime.game.api.GameNotFoundExceptionMapper;
import runtime.game.api.GameResource;
import runtime.game.api.GameResponseMapper;
import runtime.game.api.GamesResource;
import runtime.game.api.NotInGameExceptionMapper;
import runtime.game.application.GameOutputMapper;
import runtime.game.application.GetGameUseCase;
import runtime.game.application.StartGameUseCase;
import runtime.game.domain.GameFactory;
import runtime.game.domain.GameRepository;
import runtime.game.infrastructure.HeroRepositoryGameHeroes;
import runtime.game.infrastructure.GamePersistenceMapper;
import runtime.game.infrastructure.InMemoryGameRepository;
import runtime.hero.domain.HeroRepository;
import runtime.lobby.domain.LobbyRepository;

public class GameInstaller {

    private final LobbyRepository lobbyRepository;
    private final HeroRepository heroRepository;
    private final GameRepository gameRepository;

    public GameInstaller(LobbyRepository lobbyRepository, HeroRepository heroRepository) {
        this(lobbyRepository, heroRepository, new InMemoryGameRepository(new GamePersistenceMapper()));
    }

    public GameInstaller(
            LobbyRepository lobbyRepository,
            HeroRepository heroRepository,
            GameRepository gameRepository) {
        this.lobbyRepository = lobbyRepository;
        this.heroRepository = heroRepository;
        this.gameRepository = gameRepository;
    }

    public void install(ResourceConfig resourceConfig) {
        GameOutputMapper outputMapper = new GameOutputMapper(new HeroRepositoryGameHeroes(heroRepository));
        StartGameUseCase startGameUseCase =
                new StartGameUseCase(lobbyRepository, new GameFactory(), gameRepository, outputMapper);
        GetGameUseCase getGameUseCase = new GetGameUseCase(gameRepository, outputMapper);

        resourceConfig.register(GameResource.class);
        resourceConfig.register(GamesResource.class);
        resourceConfig.register(new GameExceptionMapper());
        resourceConfig.register(new GameNotFoundExceptionMapper());
        resourceConfig.register(new NotInGameExceptionMapper());

        resourceConfig.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(startGameUseCase).to(StartGameUseCase.class);
                bind(getGameUseCase).to(GetGameUseCase.class);
                bind(new GameResponseMapper()).to(GameResponseMapper.class);
            }
        });
    }
}
