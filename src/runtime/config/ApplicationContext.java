package runtime.config;

import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;
import runtime.equipmentV2.EquipmentInstaller;
import runtime.game.GameInstaller;
import runtime.hero.HeroInstaller;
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

        new SessionInstaller(jwtSecret, playerRepository, passwordHasher).install(resourceConfig);

        PlayerInstaller playerInstaller = new PlayerInstaller(playerRepository, passwordHasher);
        playerInstaller.install(resourceConfig);

        HeroInstaller heroInstaller = new HeroInstaller();
        heroInstaller.install(resourceConfig);

        LobbyInstaller lobbyInstaller = new LobbyInstaller(playerInstaller.playerRepository());
        lobbyInstaller.install(resourceConfig);
        new GameInstaller(lobbyInstaller.lobbyRepository(), heroInstaller.heroRepository())
                .install(resourceConfig);

        return resourceConfig;
    }
}