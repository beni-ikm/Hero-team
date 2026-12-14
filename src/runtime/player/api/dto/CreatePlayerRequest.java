package runtime.player.api.dto;

public record CreatePlayerRequest(String pseudonym, String email, String password) {
}
