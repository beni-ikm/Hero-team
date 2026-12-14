package runtime.config;

import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;
import runtime.equipmentV2.EquipmentInstaller;
import runtime.game.GameInstaller;
import runtime.game.domain.GameRepository;
import runtime.game.infrastructure.GamePersistenceMapper;
import runtime.game.infrastructure.InMemoryGameRepository;
import runtime.hero.HeroInstaller;
import runtime.hero.domain.HeroRepository;
import runtime.hero.infrastructure.InMemoryHeroRepository;
import runtime.lobby.LobbyInstaller;
import runtime.player.domain.PasswordHasher;
import runtime.player.domain.PlayerRepository;
import runtime.player.PlayerInstaller;
import runtime.player.infrastructure.InMemoryPlayerRepository;
import runtime.player.infrastructure.PlayerPersistenceMapper;
import runtime.player.infrastructure.security.Argon2PasswordHasher;
import runtime.session.SessionInstaller;

public class ApplicationContext {

    private ApplicationContext() {}

    public static ResourceConfig createResourceConfig() {
        ResourceConfig resourceConfig =
                new ResourceConfig().property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);

        String jwtSecret = System.getenv("JWT_SECRET");
        if (jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalStateException("JWT_SECRET must be configured");
        }

        PlayerRepository playerRepository =
                new InMemoryPlayerRepository(new PlayerPersistenceMapper());
        PasswordHasher passwordHasher = new Argon2PasswordHasher();

        new EquipmentInstaller().install(resourceConfig);

        PlayerInstaller playerInstaller = new PlayerInstaller(playerRepository, passwordHasher);
        playerInstaller.install(resourceConfig);

        new SessionInstaller(jwtSecret, playerRepository, passwordHasher).install(resourceConfig);

        HeroRepository heroRepository = new InMemoryHeroRepository();
        LobbyInstaller lobbyInstaller = new LobbyInstaller(playerRepository, heroRepository);
        GameRepository gameRepository = new InMemoryGameRepository(new GamePersistenceMapper());
        HeroInstaller heroInstaller = new HeroInstaller(heroRepository);
        heroInstaller.install(resourceConfig, gameRepository, lobbyInstaller.lobbyRepository());
        lobbyInstaller.install(resourceConfig);

        new GameInstaller(lobbyInstaller.lobbyRepository(), heroInstaller.heroRepository(), gameRepository)
                .install(resourceConfig);
        return resourceConfig;
    }
}