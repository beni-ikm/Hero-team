package runtime.player;

import jakarta.inject.Singleton;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;
import runtime.player.api.*;
import runtime.player.application.PlayerOutputMapper;
import runtime.player.application.CreatePlayerUseCase;
import runtime.player.application.GetPlayerProfileUseCase;
import runtime.player.domain.PasswordHasher;
import runtime.player.domain.PlayerRepository;
import runtime.shared.api.ApiExceptionMapper;

public class PlayerInstaller {

    private final PlayerRepository playerRepository;
    private final PasswordHasher passwordHasher;

    public PlayerInstaller(PlayerRepository playerRepository, PasswordHasher passwordHasher) {
        this.playerRepository = playerRepository;
        this.passwordHasher = passwordHasher;
    }
    public PlayerRepository playerRepository() { return playerRepository; }

    public void install(ResourceConfig resourceConfig) {
        resourceConfig.register(PlayerResource.class);
        resourceConfig.register(ApiExceptionMapper.class);
        PlayerOutputMapper outputMapper = new PlayerOutputMapper();
        CreatePlayerUseCase createAccountUseCase =
                new CreatePlayerUseCase(playerRepository, outputMapper, passwordHasher);
        CreatePlayerRequestMapper requestMapper = new CreatePlayerRequestMapper();

        resourceConfig.register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(playerRepository).to(PlayerRepository.class);
                bind(GetPlayerProfileUseCase.class).to(GetPlayerProfileUseCase.class).in(Singleton.class);
                bind(createAccountUseCase).to(CreatePlayerUseCase.class);
                bind(requestMapper).to(CreatePlayerRequestMapper.class);
            }
        });

        resourceConfig.register(new InvalidPlayerExceptionMapper());
        resourceConfig.register(new TakenPlayerEmailExceptionMapper());
        resourceConfig.register(new TakenPlayerPseudonymExceptionMapper());

    }
}