package runtime.lobby.infrastructure;

import runtime.lobby.application.port.PlayerPseudonyms;
import runtime.lobby.domain.partOfLobby.PlayerId;
import runtime.player.domain.PlayerRepository;

import java.util.Objects;
import java.util.Optional;

public class PlayerRepositoryPseudonyms implements PlayerPseudonyms {

    private final PlayerRepository playerRepository;

    public PlayerRepositoryPseudonyms(PlayerRepository playerRepository) {
        this.playerRepository = Objects.requireNonNull(playerRepository);
    }

    @Override
    public Optional<String> pseudonymOf(PlayerId playerId) {
        return playerRepository.findById(playerId.value())
                .map(player -> player.playerPseudonym().value());
    }
}
