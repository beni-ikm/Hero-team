package runtime.config;

import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;
import runtime.equipmentV2.EquipmentInstaller;
import runtime.game.GameInstaller;
import runtime.lobby.LobbyInstaller;
import runtime.player.PlayerInstaller;

public class ApplicationContext {

    private ApplicationContext() {}

    public static ResourceConfig createResourceConfig() {
        ResourceConfig resourceConfig =
                new ResourceConfig().property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);

        new EquipmentInstaller().install(resourceConfig);

        PlayerInstaller playerInstaller = new PlayerInstaller();
        playerInstaller.install(resourceConfig);

        LobbyInstaller lobbyInstaller = new LobbyInstaller(playerInstaller.playerRepository());
        lobbyInstaller.install(resourceConfig);
        new GameInstaller(lobbyInstaller.lobbyRepository()).install(resourceConfig);

        return resourceConfig;
    }
}