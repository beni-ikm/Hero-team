package runtime.player.application;

import jakarta.inject.Inject;
import runtime.player.domain.Player;
import runtime.player.domain.PlayerRepository;
import runtime.shared.api.ApiException;

import java.util.Objects;

public class GetPlayerProfileUseCase {

    private final PlayerRepository playerRepository;

    @Inject
    public GetPlayerProfileUseCase(PlayerRepository playerRepository) {
        this.playerRepository = Objects.requireNonNull(playerRepository);
    }

    public PlayerProfileOutput execute(GetPlayerProfileQuery query) {
        if (!query.requesterPlayerId().equals(query.targetPlayerId())) {
            throw new ApiException(403, "FORBIDDEN", "You can only view your own profile");
        }

        Player player = playerRepository.findById(query.targetPlayerId())
                .orElseThrow(() -> new ApiException(404, "PLAYER_NOT_FOUND", "Player not found."));

        return new PlayerProfileOutput(player.playerId().value(), player.playerPseudonym().value(), player.playerEmail().value());
    }
}